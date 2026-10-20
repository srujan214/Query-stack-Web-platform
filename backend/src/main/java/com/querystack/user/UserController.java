package com.querystack.user;

import com.querystack.common.ApiResponse;
import com.querystack.common.PagedResponse;
import com.querystack.security.UserPrincipal;
import com.querystack.user.UserDtos.LeaderboardUserDto;
import com.querystack.user.UserDtos.UserProfileResponse;
import com.querystack.user.UserDtos.UserSummaryDto;
import com.querystack.user.UserDtos.UserUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User profile and contributor operations")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get user public profile by username")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfile(@PathVariable String username) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserProfile(username)));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserSummaryDto>> updateProfile(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestBody UserUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(userService.updateProfile(currentUser.getId(), request)));
    }

    @GetMapping("/contributors/top")
    @Operation(summary = "Get top contributors for sidebar widget and leaderboard")
    public ResponseEntity<ApiResponse<List<LeaderboardUserDto>>> getTopContributors(
            @RequestParam(defaultValue = "5") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(userService.getTopContributors(limit)));
    }

    @GetMapping
    @Operation(summary = "Get paged users")
    public ResponseEntity<ApiResponse<PagedResponse<UserSummaryDto>>> getAllUsers(
            @PageableDefault(size = 20, sort = "reputation", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(userService.getAllUsers(pageable))));
    }
}
