package com.querystack.answer;

import com.querystack.answer.AnswerDtos.AnswerCreateRequest;
import com.querystack.answer.AnswerDtos.AnswerResponse;
import com.querystack.answer.AnswerDtos.AnswerUpdateRequest;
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
@RequestMapping("/api/answers")
@Tag(name = "Answers", description = "Answer submission, voting, and acceptance")
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @GetMapping("/question/{questionId}")
    @Operation(summary = "Get all answers for a question with sorting")
    public ResponseEntity<ApiResponse<List<AnswerResponse>>> getAnswers(
            @PathVariable Long questionId,
            @RequestParam(required = false, defaultValue = "accepted") String sortBy,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(answerService.getAnswersForQuestion(questionId, sortBy, userId)));
    }

    @PostMapping("/question/{questionId}")
    @Operation(summary = "Submit an answer to a question")
    public ResponseEntity<ApiResponse<AnswerResponse>> createAnswer(
            @PathVariable Long questionId,
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody AnswerCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Answer posted successfully",
                        answerService.createAnswer(currentUser.getId(), questionId, request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an answer")
    public ResponseEntity<ApiResponse<AnswerResponse>> updateAnswer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody AnswerUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Answer updated successfully",
                answerService.updateAnswer(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an answer")
    public ResponseEntity<ApiResponse<Void>> deleteAnswer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        answerService.deleteAnswer(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Answer deleted successfully", null));
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "Accept an answer as the solution (question author only)")
    public ResponseEntity<ApiResponse<AnswerResponse>> acceptAnswer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success("Answer accepted as solution",
                answerService.acceptAnswer(currentUser.getId(), id)));
    }
}
