package com.querystack.vote;

import com.querystack.common.ApiResponse;
import com.querystack.security.UserPrincipal;
import com.querystack.vote.VoteDtos.VoteRequest;
import com.querystack.vote.VoteDtos.VoteResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/votes")
@Tag(name = "Votes", description = "Upvoting and downvoting for questions and answers")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @PostMapping
    @Operation(summary = "Cast or toggle an upvote or downvote")
    public ResponseEntity<ApiResponse<VoteResponse>> castVote(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody VoteRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(voteService.castVote(currentUser.getId(), request)));
    }
}
