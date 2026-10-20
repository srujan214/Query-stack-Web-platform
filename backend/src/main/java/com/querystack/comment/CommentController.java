package com.querystack.comment;

import com.querystack.comment.CommentDtos.CommentCreateRequest;
import com.querystack.comment.CommentDtos.CommentResponse;
import com.querystack.common.ApiResponse;
import com.querystack.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@Tag(name = "Comments", description = "Comment threads for questions and answers")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/question/{questionId}")
    @Operation(summary = "Get comments for a question")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getQuestionComments(@PathVariable Long questionId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getCommentsForQuestion(questionId)));
    }

    @GetMapping("/answer/{answerId}")
    @Operation(summary = "Get comments for an answer")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getAnswerComments(@PathVariable Long answerId) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getCommentsForAnswer(answerId)));
    }

    @PostMapping
    @Operation(summary = "Add a comment to a question or answer")
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Comment added", commentService.addComment(currentUser.getId(), request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a comment")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        commentService.deleteComment(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted", null));
    }
}
