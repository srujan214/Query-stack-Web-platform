package com.querystack.comment;

import com.querystack.answer.Answer;
import com.querystack.answer.AnswerRepository;
import com.querystack.comment.CommentDtos.CommentCreateRequest;
import com.querystack.comment.CommentDtos.CommentResponse;
import com.querystack.common.Exceptions.BadRequestException;
import com.querystack.common.Exceptions.ForbiddenException;
import com.querystack.common.Exceptions.ResourceNotFoundException;
import com.querystack.notification.NotificationService;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import com.querystack.user.User;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CommentService(CommentRepository commentRepository,
                          QuestionRepository questionRepository,
                          AnswerRepository answerRepository,
                          UserRepository userRepository,
                          NotificationService notificationService) {
        this.commentRepository = commentRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsForQuestion(Long questionId) {
        return commentRepository.findByQuestionId(questionId, Sort.by(Sort.Direction.ASC, "createdAt"))
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsForAnswer(Long answerId) {
        return commentRepository.findByAnswerId(answerId, Sort.by(Sort.Direction.ASC, "createdAt"))
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public CommentResponse addComment(Long userId, CommentCreateRequest request) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getQuestionId() == null && request.getAnswerId() == null) {
            throw new BadRequestException("Must specify either questionId or answerId");
        }

        Question question = null;
        Answer answer = null;
        Long notifyRecipientId = null;
        String link = "";

        if (request.getQuestionId() != null) {
            question = questionRepository.findById(request.getQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
            notifyRecipientId = question.getAuthor().getId();
            link = "/questions/" + question.getSlug();
        } else {
            answer = answerRepository.findById(request.getAnswerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Answer not found"));
            notifyRecipientId = answer.getAuthor().getId();
            link = "/questions/" + answer.getQuestion().getSlug();
        }

        Comment comment = Comment.builder()
                .author(author)
                .question(question)
                .answer(answer)
                .content(request.getContent().trim())
                .build();

        Comment saved = commentRepository.save(comment);

        if (notifyRecipientId != null) {
            notificationService.sendNotification(
                    notifyRecipientId,
                    author.getId(),
                    "COMMENT_POSTED",
                    "New comment on your discussion",
                    author.getUsername() + " commented: " + truncate(request.getContent(), 60),
                    link
            );
        }

        return mapToDto(saved);
    }

    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isAuthor = comment.getAuthor().getId().equals(userId);
        boolean isModOrAdmin = "ROLE_MODERATOR".equals(user.getRole()) || "ROLE_ADMIN".equals(user.getRole());

        if (!isAuthor && !isModOrAdmin) {
            throw new ForbiddenException("You do not have permission to delete this comment");
        }

        commentRepository.delete(comment);
    }

    public CommentResponse mapToDto(Comment c) {
        UserSummaryDto authorDto = UserSummaryDto.builder()
                .id(c.getAuthor().getId())
                .username(c.getAuthor().getUsername())
                .fullName(c.getAuthor().getFullName())
                .avatarUrl(c.getAuthor().getAvatarUrl())
                .reputation(c.getAuthor().getReputation())
                .level(c.getAuthor().getLevel())
                .role(c.getAuthor().getRole())
                .build();

        return CommentResponse.builder()
                .id(c.getId())
                .content(c.getContent())
                .author(authorDto)
                .questionId(c.getQuestion() != null ? c.getQuestion().getId() : null)
                .answerId(c.getAnswer() != null ? c.getAnswer().getId() : null)
                .createdAt(c.getCreatedAt())
                .build();
    }

    private String truncate(String text, int len) {
        if (text == null) return "";
        return text.length() <= len ? text : text.substring(0, len) + "...";
    }
}
