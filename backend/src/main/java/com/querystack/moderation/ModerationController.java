package com.querystack.moderation;

import com.querystack.common.ApiResponse;
import com.querystack.common.PagedResponse;
import com.querystack.moderation.ModerationDtos.*;
import com.querystack.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/moderation")
@Tag(name = "Moderation", description = "Report submission and moderation dashboard")
public class ModerationController {

    private final ModerationService moderationService;

    public ModerationController(ModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @PostMapping("/reports")
    @Operation(summary = "Submit a content or user abuse report")
    public ResponseEntity<ApiResponse<ReportResponse>> submitReport(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody ReportCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Report submitted successfully",
                        moderationService.submitReport(currentUser.getId(), request)));
    }

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    @Operation(summary = "Get reports queue for moderation (Moderators & Admins)")
    public ResponseEntity<ApiResponse<PagedResponse<ReportResponse>>> getReports(
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(
                moderationService.getReports(status, pageable)
        )));
    }

    @PostMapping("/reports/resolve")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    @Operation(summary = "Resolve or take action on a report (Moderators & Admins)")
    public ResponseEntity<ApiResponse<ReportResponse>> resolveReport(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody ModerationActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Action applied",
                moderationService.resolveReport(currentUser.getId(), request)));
    }

    @GetMapping("/audit-log")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    @Operation(summary = "Get moderation audit actions log")
    public ResponseEntity<ApiResponse<PagedResponse<ModerationActionResponse>>> getAuditLog(
            @PageableDefault(size = 25) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(
                moderationService.getAuditLog(pageable)
        )));
    }
}
