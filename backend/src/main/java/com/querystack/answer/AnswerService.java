package com.querystack.answer;

import com.querystack.answer.AnswerDtos.AnswerCreateRequest;
import com.querystack.answer.AnswerDtos.AnswerResponse;
import com.querystack.answer.AnswerDtos.AnswerUpdateRequest;
import com.querystack.common.Exceptions.ForbiddenException;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.notification.NotificationService;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import com.querystack.reputation.ReputationService;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import com.querystack.vote.Vote;
import com.querystack.vote.VoteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AnswerService {

    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final VoteRepository voteRepository;
    private final NotificationService notificationService;
    private final ReputationService reputationService;

    public AnswerService(AnswerRepository answerRepository,
                         QuestionRepository questionRepository,
                         UserRepository userRepository,
                         VoteRepository voteRepository,
                         NotificationService notificationService,
                         ReputationService reputationService) {
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.voteRepository = voteRepository;
        this.notificationService = notificationService;
        this.reputationService = reputationService;
    }

    @Transactional(readOnly = true)
    public List<AnswerResponse> getAnswersForQuestion(Long questionId, String sortBy, Long currentUserId) {
        List<Answer> answers;

        if ("newest".equalsIgnoreCase(sortBy)) {
            answers = answerRepository.findByQuestionId(questionId, Sort.by(Sort.Direction.DESC, "createdAt"));
        } else if ("oldest".equalsIgnoreCase(sortBy)) {
            answers = answerRepository.findByQuestionId(questionId, Sort.by(Sort.Direction.ASC, "createdAt"));
        } else {
            answers = answerRepository.findAnswersForQuestion(questionId);
        }

        return answers.stream()
                .map(a -> mapToDto(a, currentUserId))
                .collect(Collectors.toList());
    }

    @Transactional
    public AnswerResponse createAnswer(Long userId, Long questionId, AnswerCreateRequest request) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if ("CLOSED".equalsIgnoreCase(question.getStatus())) {
            throw new ForbiddenException("This question is closed and cannot receive new answers");
        }

        Answer answer = Answer.builder()
                .question(question)
                .author(author)
                .content(request.getContent().trim())
                .voteCount(0)
                .isAccepted(false)
                .isAiGenerated(Boolean.TRUE.equals(request.getIsAiGenerated()))
                .build();

        Answer saved = answerRepository.save(answer);

        question.setAnswerCount(question.getAnswerCount() + 1);
        if ("OPEN".equals(question.getStatus())) {
            question.setStatus("ANSWERED");
        }
        questionRepository.save(question);

        notificationService.sendNotification(
                question.getAuthor().getId(),
                author.getId(),
                "ANSWER_POSTED",
                "New Answer on your question",
                author.getUsername() + " answered: " + question.getTitle(),
                "/questions/" + question.getSlug()
        );

        reputationService.addReputation(author.getId(), 10, "ANSWER_POSTED", saved.getId());
        reputationService.awardBadgeIfNotPresent(author, "first-answer");

        return mapToDto(saved, userId);
    }

    @Transactional
    public AnswerResponse updateAnswer(Long userId, Long answerId, AnswerUpdateRequest request) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Answer not found"));

        if (!answer.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to edit this answer");
        }

        answer.setContent(request.getContent().trim());
        Answer saved = answerRepository.save(answer);
        return mapToDto(saved, userId);
    }

    @Transactional
    public void deleteAnswer(Long userId, Long answerId) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Answer not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isAuthor = answer.getAuthor().getId().equals(userId);
        boolean isModOrAdmin = "ROLE_MODERATOR".equals(user.getRole()) || "ROLE_ADMIN".equals(user.getRole());

        if (!isAuthor && !isModOrAdmin) {
            throw new ForbiddenException("You do not have permission to delete this answer");
        }

        Question question = answer.getQuestion();
        question.setAnswerCount(Math.max(0, question.getAnswerCount() - 1));
        if (Boolean.TRUE.equals(answer.getIsAccepted())) {
            question.setAcceptedAnswerId(null);
            question.setStatus("ANSWERED");
        }
        questionRepository.save(question);

        answerRepository.delete(answer);
    }

    @Transactional
    public AnswerResponse acceptAnswer(Long userId, Long answerId) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Answer not found"));

        Question question = answer.getQuestion();

        if (!question.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("Only the author of the question can accept an answer");
        }

        if (question.getAcceptedAnswerId() != null) {
            answerRepository.findById(question.getAcceptedAnswerId()).ifPresent(prev -> {
                prev.setIsAccepted(false);
                answerRepository.save(prev);
            });
        }

        answer.setIsAccepted(true);
        Answer saved = answerRepository.save(answer);

        question.setAcceptedAnswerId(saved.getId());
        question.setStatus("RESOLVED");
        questionRepository.save(question);

        reputationService.addReputation(answer.getAuthor().getId(), 15, "ANSWER_ACCEPTED", saved.getId());
        reputationService.awardBadgeIfNotPresent(answer.getAuthor(), "problem-solver");

        reputationService.addReputation(userId, 2, "ACCEPTED_BONUS", question.getId());

        notificationService.sendNotification(
                answer.getAuthor().getId(),
                userId,
                "ANSWER_ACCEPTED",
                "Answer Accepted!",
                "Your answer on '" + question.getTitle() + "' was accepted as the solution!",
                "/questions/" + question.getSlug()
        );

        return mapToDto(saved, userId);
    }

    public AnswerResponse mapToDto(Answer a, Long currentUserId) {
        Integer userVote = 0;
        if (currentUserId != null) {
            Optional<Vote> vote = voteRepository.findByUserIdAndTargetTypeAndTargetId(currentUserId, "ANSWER", a.getId());
            if (vote.isPresent()) {
                userVote = (int) vote.get().getVoteType();
            }
        }

        UserSummaryDto authorDto = UserSummaryDto.builder()
                .id(a.getAuthor().getId())
                .username(a.getAuthor().getUsername())
                .fullName(a.getAuthor().getFullName())
                .avatarUrl(a.getAuthor().getAvatarUrl())
                .reputation(a.getAuthor().getReputation())
                .level(a.getAuthor().getLevel())
                .role(a.getAuthor().getRole())
                .build();

        String badge = null;
        int rep = a.getAuthor().getReputation();
        if (rep >= 2000) badge = "★ Top 1%";
        else if (rep >= 1000) badge = "★ Top 3%";
        else if (rep >= 500) badge = "★ Top 5%";
        else if (rep >= 200) badge = "★ Top 10%";

        return AnswerResponse.builder()
                .id(a.getId())
                .questionId(a.getQuestion().getId())
                .content(a.getContent())
                .author(authorDto)
                .authorBadge(badge)
                .voteCount(a.getVoteCount())
                .isAccepted(Boolean.TRUE.equals(a.getIsAccepted()))
                .isAiGenerated(Boolean.TRUE.equals(a.getIsAiGenerated()))
                .userVote(userVote)
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
