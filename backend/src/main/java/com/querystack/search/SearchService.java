package com.querystack.search;

import com.querystack.community.CommunityRepository;
import com.querystack.community.CommunityService;
import com.querystack.question.QuestionRepository;
import com.querystack.question.QuestionService;
import com.querystack.search.SearchDtos.SearchResultsResponse;
import com.querystack.tag.TagRepository;
import com.querystack.tag.TagService;
import com.querystack.user.UserRepository;
import com.querystack.user.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchService {

    private final QuestionRepository questionRepository;
    private final QuestionService questionService;
    private final TagRepository tagRepository;
    private final TagService tagService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final CommunityRepository communityRepository;
    private final CommunityService communityService;

    public SearchService(QuestionRepository questionRepository,
                         QuestionService questionService,
                         TagRepository tagRepository,
                         TagService tagService,
                         UserRepository userRepository,
                         UserService userService,
                         CommunityRepository communityRepository,
                         CommunityService communityService) {
        this.questionRepository = questionRepository;
        this.questionService = questionService;
        this.tagRepository = tagRepository;
        this.tagService = tagService;
        this.userRepository = userRepository;
        this.userService = userService;
        this.communityRepository = communityRepository;
        this.communityService = communityService;
    }

    @Transactional(readOnly = true)
    public SearchResultsResponse searchAll(String query, Long currentUserId, int limit) {
        String cleanQuery = query != null ? query.trim() : "";
        if (cleanQuery.isBlank()) {
            return SearchResultsResponse.builder()
                    .query("")
                    .questions(java.util.Collections.emptyList())
                    .tags(java.util.Collections.emptyList())
                    .users(java.util.Collections.emptyList())
                    .communities(java.util.Collections.emptyList())
                    .totalMatches(0)
                    .build();
        }

        PageRequest pageRequest = PageRequest.of(0, limit);

        var questions = questionRepository.searchQuestions(cleanQuery, pageRequest)
                .map(q -> questionService.mapToSummaryResponse(q, currentUserId))
                .getContent();

        var tags = tagRepository.searchTags(cleanQuery, pageRequest)
                .map(tagService::mapToDto)
                .getContent();

        var users = userRepository.searchUsers(cleanQuery, pageRequest)
                .map(userService::mapToSummary)
                .getContent();

        var communities = communityRepository.searchCommunities(cleanQuery, pageRequest)
                .map(c -> communityService.mapToDto(c, currentUserId))
                .getContent();

        long total = questions.size() + tags.size() + users.size() + communities.size();

        return SearchResultsResponse.builder()
                .query(cleanQuery)
                .questions(questions)
                .tags(tags)
                .users(users)
                .communities(communities)
                .totalMatches(total)
                .build();
    }
}
