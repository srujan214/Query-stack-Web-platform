package com.querystack.question;

import com.querystack.bookmark.BookmarkRepository;
import com.querystack.common.Exceptions.ForbiddenException;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.community.Community;
import com.querystack.community.CommunityRepository;
import com.querystack.question.QuestionDtos.*;
import com.querystack.reputation.ReputationService;
import com.querystack.tag.Tag;
import com.querystack.tag.TagRepository;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import com.querystack.vote.Vote;
import com.querystack.vote.VoteRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuestionDraftRepository draftRepository;
    private final UserRepository userRepository;
    private final CommunityRepository communityRepository;
    private final TagRepository tagRepository;
    private final BookmarkRepository bookmarkRepository;
    private final VoteRepository voteRepository;
    private final ReputationService reputationService;

    public QuestionService(QuestionRepository questionRepository,
                           QuestionDraftRepository draftRepository,
                           UserRepository userRepository,
                           CommunityRepository communityRepository,
                           TagRepository tagRepository,
                           BookmarkRepository bookmarkRepository,
                           VoteRepository voteRepository,
                           ReputationService reputationService) {
        this.questionRepository = questionRepository;
        this.draftRepository = draftRepository;
        this.userRepository = userRepository;
        this.communityRepository = communityRepository;
        this.tagRepository = tagRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.voteRepository = voteRepository;
        this.reputationService = reputationService;
    }

    @Transactional(readOnly = true)
    public Page<QuestionSummaryResponse> getFeed(
            String feed,
            String tag,
            String community,
            String search,
            Long currentUserId,
            Pageable pageable
    ) {
        Page<Question> questionsPage;

        if (search != null && !search.isBlank()) {
            questionsPage = questionRepository.searchQuestions(search.trim(), pageable);
        } else if (tag != null && !tag.isBlank()) {
            questionsPage = questionRepository.findByTagName(tag.trim(), pageable);
        } else if (community != null && !community.isBlank()) {
            questionsPage = questionRepository.findByCommunitySlug(community.trim(), pageable);
        } else if ("unanswered".equalsIgnoreCase(feed)) {
            questionsPage = questionRepository.findUnanswered(pageable);
        } else if ("following".equalsIgnoreCase(feed) && currentUserId != null) {
            questionsPage = questionRepository.findFollowingFeed(currentUserId, pageable);
        } else if ("bookmarks".equalsIgnoreCase(feed) && currentUserId != null) {
            questionsPage = questionRepository.findBookmarkedByUserId(currentUserId, pageable);
        } else if ("top".equalsIgnoreCase(feed)) {
            Pageable sortedByVotes = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "voteCount"));
            questionsPage = questionRepository.findAllPublished(sortedByVotes);
        } else if ("new".equalsIgnoreCase(feed)) {
            Pageable sortedByNew = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
            questionsPage = questionRepository.findAllPublished(sortedByNew);
        } else {
            Pageable sortedHot = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "voteCount").and(Sort.by(Sort.Direction.DESC, "createdAt")));
            questionsPage = questionRepository.findAllPublished(sortedHot);
        }

        return questionsPage.map(q -> mapToSummaryResponse(q, currentUserId));
    }

    @Transactional
    public QuestionDetailResponse getQuestionDetail(String slug, Long currentUserId) {
        Question question = questionRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with slug: " + slug));

        question.setViewCount(question.getViewCount() + 1);
        questionRepository.save(question);

        boolean isBookmarked = false;
        Integer userVote = 0;
        if (currentUserId != null) {
            isBookmarked = bookmarkRepository.existsByUserIdAndQuestionId(currentUserId, question.getId());
            Optional<Vote> vote = voteRepository.findByUserIdAndTargetTypeAndTargetId(currentUserId, "QUESTION", question.getId());
            if (vote.isPresent()) {
                userVote = (int) vote.get().getVoteType();
            }
        }

        List<String> tagNames = question.getTags().stream().map(Tag::getName).sorted().collect(Collectors.toList());

        return QuestionDetailResponse.builder()
                .id(question.getId())
                .title(question.getTitle())
                .slug(question.getSlug())
                .content(question.getContent())
                .author(mapUserToSummary(question.getAuthor()))
                .authorBadge(getAuthorBadge(question.getAuthor()))
                .tags(tagNames)
                .voteCount(question.getVoteCount())
                .answerCount(question.getAnswerCount())
                .viewCount(question.getViewCount())
                .acceptedAnswerId(question.getAcceptedAnswerId())
                .status(question.getStatus())
                .isBookmarked(isBookmarked)
                .userVote(userVote)
                .communityName(question.getCommunity() != null ? question.getCommunity().getName() : null)
                .communitySlug(question.getCommunity() != null ? question.getCommunity().getSlug() : null)
                .aiSummary(question.getAiSummary())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt())
                .build();
    }

    @Transactional
    public QuestionDetailResponse createQuestion(Long userId, QuestionCreateRequest request) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Community community = null;
        if (request.getCommunityId() != null) {
            community = communityRepository.findById(request.getCommunityId()).orElse(null);
            if (community != null) {
                community.setQuestionCount(community.getQuestionCount() + 1);
                communityRepository.save(community);
            }
        }

        String baseSlug = generateSlug(request.getTitle());
        String slug = baseSlug;
        int counter = 1;
        while (questionRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter++;
        }

        Set<Tag> tags = new HashSet<>();
        for (String rawTagName : request.getTags()) {
            String clean = rawTagName.toLowerCase().trim().replaceAll("[^a-z0-9-]", "");
            if (!clean.isBlank()) {
                Tag tag = tagRepository.findByName(clean).orElseGet(() -> {
                    Tag newTag = Tag.builder().name(clean).description("Discussions tagged with " + clean).questionCount(0).build();
                    return tagRepository.save(newTag);
                });
                tag.setQuestionCount(tag.getQuestionCount() + 1);
                tagRepository.save(tag);
                tags.add(tag);
            }
        }

        Question question = Question.builder()
                .title(request.getTitle().trim())
                .slug(slug)
                .content(request.getContent().trim())
                .author(author)
                .community(community)
                .status("OPEN")
                .voteCount(0)
                .answerCount(0)
                .viewCount(0)
                .isDraft(false)
                .tags(tags)
                .build();

        Question saved = questionRepository.save(question);

        draftRepository.deleteByUserId(userId);

        reputationService.addReputation(author.getId(), 5, "QUESTION_POSTED", saved.getId());
        reputationService.awardBadgeIfNotPresent(author, "first-question");

        return getQuestionDetail(saved.getSlug(), userId);
    }

    @Transactional
    public QuestionDetailResponse updateQuestion(Long userId, Long questionId, QuestionUpdateRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if (!question.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to edit this question");
        }

        question.setTitle(request.getTitle().trim());
        question.setContent(request.getContent().trim());

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<Tag> updatedTags = new HashSet<>();
            for (String raw : request.getTags()) {
                String clean = raw.toLowerCase().trim().replaceAll("[^a-z0-9-]", "");
                if (!clean.isBlank()) {
                    Tag tag = tagRepository.findByName(clean).orElseGet(() ->
                            tagRepository.save(Tag.builder().name(clean).questionCount(1).build())
                    );
                    updatedTags.add(tag);
                }
            }
            question.setTags(updatedTags);
        }

        Question saved = questionRepository.save(question);
        return getQuestionDetail(saved.getSlug(), userId);
    }

    @Transactional
    public void deleteQuestion(Long userId, Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isAuthor = question.getAuthor().getId().equals(userId);
        boolean isModOrAdmin = "ROLE_MODERATOR".equals(user.getRole()) || "ROLE_ADMIN".equals(user.getRole());

        if (!isAuthor && !isModOrAdmin) {
            throw new ForbiddenException("You do not have permission to delete this question");
        }

        questionRepository.delete(question);
    }

    @Transactional
    public void saveDraft(Long userId, QuestionDraftDto draftDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        QuestionDraft draft = draftRepository.findByUserId(userId)
                .orElseGet(() -> QuestionDraft.builder().user(user).build());

        draft.setTitle(draftDto.getTitle());
        draft.setContent(draftDto.getContent());
        draft.setTags(draftDto.getTags());
        draft.setCommunityId(draftDto.getCommunityId());

        draftRepository.save(draft);
    }

    @Transactional(readOnly = true)
    public QuestionDraftDto getDraft(Long userId) {
        return draftRepository.findByUserId(userId)
                .map(d -> QuestionDraftDto.builder()
                        .title(d.getTitle())
                        .content(d.getContent())
                        .tags(d.getTags())
                        .communityId(d.getCommunityId())
                        .updatedAt(d.getUpdatedAt())
                        .build())
                .orElse(null);
    }

    @Transactional
    public void deleteDraft(Long userId) {
        draftRepository.deleteByUserId(userId);
    }

    public QuestionSummaryResponse mapToSummaryResponse(Question q, Long currentUserId) {
        boolean isBookmarked = false;
        Integer userVote = 0;
        if (currentUserId != null) {
            isBookmarked = bookmarkRepository.existsByUserIdAndQuestionId(currentUserId, q.getId());
            Optional<Vote> vote = voteRepository.findByUserIdAndTargetTypeAndTargetId(currentUserId, "QUESTION", q.getId());
            if (vote.isPresent()) {
                userVote = (int) vote.get().getVoteType();
            }
        }

        String preview = cleanMarkdownForPreview(q.getContent(), 180);
        List<String> tagNames = q.getTags().stream().map(Tag::getName).sorted().collect(Collectors.toList());

        return QuestionSummaryResponse.builder()
                .id(q.getId())
                .title(q.getTitle())
                .slug(q.getSlug())
                .preview(preview)
                .author(mapUserToSummary(q.getAuthor()))
                .authorBadge(getAuthorBadge(q.getAuthor()))
                .tags(tagNames)
                .voteCount(q.getVoteCount())
                .answerCount(q.getAnswerCount())
                .viewCount(q.getViewCount())
                .status(q.getStatus())
                .hasAcceptedAnswer(q.getAcceptedAnswerId() != null)
                .isBookmarked(isBookmarked)
                .userVote(userVote)
                .communityName(q.getCommunity() != null ? q.getCommunity().getName() : null)
                .communitySlug(q.getCommunity() != null ? q.getCommunity().getSlug() : null)
                .createdAt(q.getCreatedAt())
                .build();
    }

    private String cleanMarkdownForPreview(String content, int maxLen) {
        if (content == null) return "";
        String clean = content.replaceAll("```[\\s\\S]*?```", "")
                .replaceAll("`.*?`", "")
                .replaceAll("#+\\s*", "")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1")
                .replaceAll("[*_\n\r]+", " ")
                .trim();
        if (clean.length() <= maxLen) return clean;
        return clean.substring(0, maxLen).trim() + "...";
    }

    private UserSummaryDto mapUserToSummary(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .reputation(user.getReputation())
                .level(user.getLevel())
                .role(user.getRole())
                .build();
    }

    private String getAuthorBadge(User user) {
        int rep = user.getReputation();
        if (rep >= 2000) return "★ Top 1%";
        if (rep >= 1000) return "★ Top 3%";
        if (rep >= 500) return "★ Top 5%";
        if (rep >= 200) return "★ Top 10%";
        return null;
    }

    private String generateSlug(String title) {
        String slug = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-");
        if (slug.length() > 200) {
            slug = slug.substring(0, 200);
        }
        return slug;
    }
}
