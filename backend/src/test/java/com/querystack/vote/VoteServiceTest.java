package com.querystack.vote;

import com.querystack.answer.AnswerRepository;
import com.querystack.common.Exceptions.BadRequestException;
import com.querystack.notification.NotificationService;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import com.querystack.reputation.ReputationService;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock private VoteRepository voteRepository;
    @Mock private UserRepository userRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private AnswerRepository answerRepository;
    @Mock private ReputationService reputationService;
    @Mock private NotificationService notificationService;

    private VoteService voteService;

    @BeforeEach
    void setUp() {
        voteService = new VoteService(
                voteRepository,
                userRepository,
                questionRepository,
                answerRepository,
                reputationService,
                notificationService
        );
    }

    @Test
    @DisplayName("Should prevent user from voting on their own question")
    void testSelfVotingForbidden() {
        User author = User.builder().id(5L).username("author").build();
        Question question = Question.builder().id(10L).author(author).voteCount(0).build();

        when(userRepository.findById(5L)).thenReturn(Optional.of(author));
        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));

        VoteDtos.VoteRequest request = new VoteDtos.VoteRequest("QUESTION", 10L, (short) 1);

        assertThrows(BadRequestException.class, () -> voteService.castVote(5L, request));
        verify(voteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should cast new upvote successfully and increment score")
    void testCastUpvoteSuccess() {
        User author = User.builder().id(5L).username("author").build();
        User voter = User.builder().id(6L).username("voter").build();
        Question question = Question.builder().id(10L).author(author).voteCount(3).slug("test-q").build();

        when(userRepository.findById(6L)).thenReturn(Optional.of(voter));
        when(questionRepository.findById(10L)).thenReturn(Optional.of(question));
        when(voteRepository.findByUserIdAndTargetTypeAndTargetId(6L, "QUESTION", 10L)).thenReturn(Optional.empty());

        VoteDtos.VoteRequest request = new VoteDtos.VoteRequest("QUESTION", 10L, (short) 1);
        VoteDtos.VoteResponse response = voteService.castVote(6L, request);

        assertNotNull(response);
        assertEquals(4, response.getTotalVotes());
        assertEquals(1, response.getUserVote());
        verify(voteRepository).save(any(Vote.class));
        verify(reputationService).addReputation(eq(5L), eq(5), anyString(), eq(10L));
    }
}
