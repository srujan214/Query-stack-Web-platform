package com.querystack.question;

import com.querystack.common.ApiResponse;
import com.querystack.common.PagedResponse;
import com.querystack.question.QuestionDtos.*;
import com.querystack.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
@Tag(name = "Questions", description = "Question management and feeds")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    @Operation(summary = "Get questions feed with filtering and sorting")
    public ResponseEntity<ApiResponse<PagedResponse<QuestionSummaryResponse>>> getQuestions(
            @RequestParam(required = false, defaultValue = "hot") String feed,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String community,
            @RequestParam(required = false) String search,
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 15) Pageable pageable
    ) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(
                questionService.getFeed(feed, tag, community, search, userId, pageable)
        )));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get question details by slug")
    public ResponseEntity<ApiResponse<QuestionDetailResponse>> getQuestionDetail(
            @PathVariable String slug,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(questionService.getQuestionDetail(slug, userId)));
    }

    @PostMapping
    @Operation(summary = "Ask a new question")
    public ResponseEntity<ApiResponse<QuestionDetailResponse>> createQuestion(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody QuestionCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question created successfully",
                        questionService.createQuestion(currentUser.getId(), request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing question")
    public ResponseEntity<ApiResponse<QuestionDetailResponse>> updateQuestion(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody QuestionUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Question updated successfully",
                questionService.updateQuestion(currentUser.getId(), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a question")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        questionService.deleteQuestion(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Question deleted successfully", null));
    }

    @PostMapping("/drafts")
    @Operation(summary = "Save or update question draft")
    public ResponseEntity<ApiResponse<Void>> saveDraft(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody QuestionDraftDto draftDto
    ) {
        questionService.saveDraft(currentUser.getId(), draftDto);
        return ResponseEntity.ok(ApiResponse.success("Draft saved", null));
    }

    @GetMapping("/drafts")
    @Operation(summary = "Get user question draft")
    public ResponseEntity<ApiResponse<QuestionDraftDto>> getDraft(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(questionService.getDraft(currentUser.getId())));
    }

    @DeleteMapping("/drafts")
    @Operation(summary = "Discard question draft")
    public ResponseEntity<ApiResponse<Void>> deleteDraft(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        questionService.deleteDraft(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Draft deleted", null));
    }
}
