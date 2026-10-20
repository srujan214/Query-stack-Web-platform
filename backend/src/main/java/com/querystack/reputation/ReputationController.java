package com.querystack.reputation;

import com.querystack.common.ApiResponse;
import com.querystack.common.PagedResponse;
import com.querystack.reputation.ReputationDtos.GamificationProgressDto;
import com.querystack.reputation.ReputationDtos.ReputationTransactionDto;
import com.querystack.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reputation")
@Tag(name = "Reputation & Gamification", description = "Gamification progress, badges, and reputation ledger")
public class ReputationController {

    private final ReputationService reputationService;

    public ReputationController(ReputationService reputationService) {
        this.reputationService = reputationService;
    }

    @GetMapping("/progress")
    @Operation(summary = "Get current user gamification progress (level, XP, badges, streak)")
    public ResponseEntity<ApiResponse<GamificationProgressDto>> getProgress(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                reputationService.getGamificationProgress(currentUser.getId())
        ));
    }

    @GetMapping("/progress/{userId}")
    @Operation(summary = "Get gamification progress of a specific user by id")
    public ResponseEntity<ApiResponse<GamificationProgressDto>> getUserProgress(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                reputationService.getGamificationProgress(userId)
        ));
    }

    @GetMapping("/ledger")
    @Operation(summary = "Get reputation transaction history for current user")
    public ResponseEntity<ApiResponse<PagedResponse<ReputationTransactionDto>>> getLedger(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(
                reputationService.getReputationLedger(currentUser.getId(), pageable)
        )));
    }
}
