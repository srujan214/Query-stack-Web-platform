package com.querystack.bookmark;

import com.querystack.common.ApiResponse;
import com.querystack.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bookmarks")
@Tag(name = "Bookmarks", description = "Saving and bookmarking questions")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping("/toggle/{questionId}")
    @Operation(summary = "Toggle bookmark for a question")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> toggleBookmark(
            @PathVariable Long questionId,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        boolean bookmarked = bookmarkService.toggleBookmark(currentUser.getId(), questionId);
        return ResponseEntity.ok(ApiResponse.success(
                bookmarked ? "Question bookmarked" : "Question removed from bookmarks",
                Map.of("bookmarked", bookmarked)
        ));
    }
}
