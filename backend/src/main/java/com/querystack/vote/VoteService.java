package com.querystack.vote;

import com.querystack.answer.Answer;
import com.querystack.answer.AnswerRepository;
import com.querystack.common.Exceptions.BadRequestException;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.notification.NotificationService;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import com.querystack.reputation.ReputationService;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import com.querystack.vote.VoteDtos.VoteRequest;
import com.querystack.vote.VoteDtos.VoteResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class VoteService {

    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final ReputationService reputationService;
    private final NotificationService notificationService;

    public VoteService(VoteRepository voteRepository,
                       UserRepository userRepository,
                       QuestionRepository questionRepository,
                       AnswerRepository answerRepository,
                       ReputationService reputationService,
                       NotificationService notificationService) {
        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.reputationService = reputationService;
        this.notificationService = notificationService;
    }

    @Transactional
    public VoteResponse castVote(Long userId, VoteRequest request) {
        User voter = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String type = request.getTargetType().toUpperCase();
        if (!"QUESTION".equals(type) && !"ANSWER".equals(type)) {
            throw new BadRequestException("Invalid targetType: must be QUESTION or ANSWER");
        }

        User targetAuthor;
        int currentTotalVotes;
        Long questionIdForNotification;
        String questionSlug = "";

        if ("QUESTION".equals(type)) {
            Question question = questionRepository.findById(request.getTargetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
            targetAuthor = question.getAuthor();
            currentTotalVotes = question.getVoteCount();
            questionIdForNotification = question.getId();
            questionSlug = question.getSlug();
        } else {
            Answer answer = answerRepository.findById(request.getTargetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Answer not found"));
            targetAuthor = answer.getAuthor();
            currentTotalVotes = answer.getVoteCount();
            questionIdForNotification = answer.getQuestion().getId();
            questionSlug = answer.getQuestion().getSlug();
        }

        if (targetAuthor.getId().equals(userId)) {
            throw new BadRequestException("You cannot vote on your own " + type.toLowerCase());
        }

        Optional<Vote> existingVoteOpt = voteRepository.findByUserIdAndTargetTypeAndTargetId(
                userId, type, request.getTargetId()
        );

        int newTotalVotes;
        int activeUserVote;

        if (existingVoteOpt.isPresent()) {
            Vote existing = existingVoteOpt.get();
            if (existing.getVoteType().equals(request.getVoteType())) {
                voteRepository.delete(existing);
                newTotalVotes = currentTotalVotes - existing.getVoteType();
                activeUserVote = 0;

                int repChange = existing.getVoteType() > 0 ? -5 : 2;
                reputationService.addReputation(targetAuthor.getId(), repChange, "VOTE_REMOVED", request.getTargetId());
            } else {
                short oldVote = existing.getVoteType();
                existing.setVoteType(request.getVoteType());
                voteRepository.save(existing);

                int delta = request.getVoteType() - oldVote;
                newTotalVotes = currentTotalVotes + delta;
                activeUserVote = request.getVoteType();

                int repChange = (request.getVoteType() > 0) ? 7 : -7;
                reputationService.addReputation(targetAuthor.getId(), repChange, "VOTE_CHANGED", request.getTargetId());
            }
        } else {
            Vote newVote = Vote.builder()
                    .user(voter)
                    .targetType(type)
                    .targetId(request.getTargetId())
                    .voteType(request.getVoteType())
                    .build();
            voteRepository.save(newVote);

            newTotalVotes = currentTotalVotes + request.getVoteType();
            activeUserVote = request.getVoteType();

            if (request.getVoteType() > 0) {
                int rep = "QUESTION".equals(type) ? 5 : 10;
                reputationService.addReputation(targetAuthor.getId(), rep, type + "_UPVOTED", request.getTargetId());

                notificationService.sendNotification(
                        targetAuthor.getId(),
                        userId,
                        "VOTE_RECEIVED",
                        "Upvote received",
                        voter.getUsername() + " upvoted your " + type.toLowerCase(),
                        "/questions/" + questionSlug
                );
            } else {
                reputationService.addReputation(targetAuthor.getId(), -2, type + "_DOWNVOTED", request.getTargetId());
            }
        }

        if ("QUESTION".equals(type)) {
            Question question = questionRepository.findById(request.getTargetId()).orElseThrow();
            question.setVoteCount(newTotalVotes);
            questionRepository.save(question);
        } else {
            Answer answer = answerRepository.findById(request.getTargetId()).orElseThrow();
            answer.setVoteCount(newTotalVotes);
            answerRepository.save(answer);
        }

        return VoteResponse.builder()
                .targetType(type)
                .targetId(request.getTargetId())
                .totalVotes(newTotalVotes)
                .userVote(activeUserVote)
                .build();
    }
}
