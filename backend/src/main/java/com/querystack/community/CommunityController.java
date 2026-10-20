package com.querystack.community;

import com.querystack.common.ApiResponse;
import com.querystack.common.PagedResponse;
import com.querystack.community.CommunityDtos.CommunityCreateRequest;
import com.querystack.community.CommunityDtos.CommunityResponse;
import com.querystack.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/communities")
@Tag(name = "Communities", description = "Topic-based community management")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    @GetMapping("/recommended")
    @Operation(summary = "Get recommended communities for sidebar widgets")
    public ResponseEntity<ApiResponse<List<CommunityResponse>>> getRecommended(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "5") int limit
    ) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(communityService.getRecommendedCommunities(userId, limit)));
    }

    @GetMapping
    @Operation(summary = "Get all communities with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<CommunityResponse>>> getAllCommunities(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20, sort = "memberCount", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(communityService.getAllCommunities(userId, pageable))));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get community details by slug")
    public ResponseEntity<ApiResponse<CommunityResponse>> getCommunityBySlug(
            @PathVariable String slug,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(communityService.getCommunityBySlug(slug, userId)));
    }

    @PostMapping
    @Operation(summary = "Create a new community")
    public ResponseEntity<ApiResponse<CommunityResponse>> createCommunity(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody CommunityCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Community created successfully",
                        communityService.createCommunity(currentUser.getId(), request)));
    }

    @PostMapping("/{id}/join")
    @Operation(summary = "Join a community")
    public ResponseEntity<ApiResponse<Void>> joinCommunity(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        communityService.joinCommunity(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Joined community successfully", null));
    }

    @PostMapping("/{id}/leave")
    @Operation(summary = "Leave a community")
    public ResponseEntity<ApiResponse<Void>> leaveCommunity(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        communityService.leaveCommunity(currentUser.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Left community successfully", null));
    }
}
