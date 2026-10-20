package com.querystack.question;

import com.querystack.bookmark.BookmarkRepository;
import com.querystack.community.CommunityRepository;
import com.querystack.reputation.ReputationService;
import com.querystack.tag.Tag;
import com.querystack.tag.TagRepository;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import com.querystack.vote.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock private QuestionRepository questionRepository;
    @Mock private QuestionDraftRepository draftRepository;
    @Mock private UserRepository userRepository;
    @Mock private CommunityRepository communityRepository;
    @Mock private TagRepository tagRepository;
    @Mock private BookmarkRepository bookmarkRepository;
    @Mock private VoteRepository voteRepository;
    @Mock private ReputationService reputationService;

    private QuestionService questionService;

    @BeforeEach
    void setUp() {
        questionService = new QuestionService(
                questionRepository,
                draftRepository,
                userRepository,
                communityRepository,
                tagRepository,
                bookmarkRepository,
                voteRepository,
                reputationService
        );
    }

    @Test
    @DisplayName("Should create question and assign tags correctly")
    void testCreateQuestion() {
        User author = User.builder().id(1L).username("testuser").reputation(50).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(questionRepository.existsBySlug(anyString())).thenReturn(false);

        Tag tag = Tag.builder().id(10L).name("java").questionCount(0).build();
        when(tagRepository.findByName("java")).thenReturn(Optional.of(tag));

        Question saved = Question.builder()
                .id(100L)
                .title("How to write unit tests in Java 25?")
                .slug("how-to-write-unit-tests-in-java-25")
                .content("Detailed question content here with enough characters.")
                .author(author)
                .tags(new java.util.HashSet<>(List.of(tag)))
                .build();

        when(questionRepository.save(any(Question.class))).thenReturn(saved);
        when(questionRepository.findBySlug("how-to-write-unit-tests-in-java-25")).thenReturn(Optional.of(saved));

        QuestionDtos.QuestionCreateRequest request = new QuestionDtos.QuestionCreateRequest(
                "How to write unit tests in Java 25?",
                "Detailed question content here with enough characters.",
                List.of("java"),
                null
        );

        QuestionDtos.QuestionDetailResponse response = questionService.createQuestion(1L, request);

        assertNotNull(response);
        assertEquals("how-to-write-unit-tests-in-java-25", response.getSlug());
        verify(reputationService).addReputation(eq(1L), eq(5), eq("QUESTION_POSTED"), any());
    }
}
