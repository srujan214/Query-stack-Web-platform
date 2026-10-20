package com.querystack.tag;

import com.querystack.common.ApiResponse;
import com.querystack.common.PagedResponse;
import com.querystack.tag.TagDtos.TagCreateRequest;
import com.querystack.tag.TagDtos.TagResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@Tag(name = "Tags", description = "Tag discovery, trending, and creation")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/trending")
    @Operation(summary = "Get trending tags for dashboard widgets")
    public ResponseEntity<ApiResponse<List<TagResponse>>> getTrendingTags(
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(tagService.getTrendingTags(limit)));
    }

    @GetMapping
    @Operation(summary = "Get all tags with pagination")
    public ResponseEntity<ApiResponse<PagedResponse<TagResponse>>> getAllTags(
            @PageableDefault(size = 30, sort = "questionCount", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(tagService.getAllTags(pageable))));
    }

    @GetMapping("/{name}")
    @Operation(summary = "Get tag details by name")
    public ResponseEntity<ApiResponse<TagResponse>> getTagByName(@PathVariable String name) {
        return ResponseEntity.ok(ApiResponse.success(tagService.getTagByName(name)));
    }

    @PostMapping
    @Operation(summary = "Create a new tag")
    public ResponseEntity<ApiResponse<TagResponse>> createTag(@Valid @RequestBody TagCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tag created successfully", tagService.createTag(request)));
    }
}
