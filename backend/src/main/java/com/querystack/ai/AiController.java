package com.querystack.ai;

import com.querystack.ai.AiDtos.*;
import com.querystack.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI Assistant", description = "AI Question Assistance, Answer Explanations, and Knowledge Chat")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/capabilities")
    @Operation(summary = "Get configured AI capabilities and active provider status")
    public ResponseEntity<ApiResponse<AiCapabilitiesResponse>> getCapabilities() {
        return ResponseEntity.ok(ApiResponse.success(aiService.getCapabilities()));
    }

    @PostMapping("/improve-question")
    @Operation(summary = "Analyze question, enhance title, suggest tags, and detect duplicates")
    public ResponseEntity<ApiResponse<QuestionAssistanceResponse>> improveQuestion(
            @RequestBody QuestionAssistanceRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(aiService.analyzeAndImproveQuestion(request)));
    }

    @PostMapping("/explain-answer")
    @Operation(summary = "Generate beginner-friendly, technical, or code-level answer explanations")
    public ResponseEntity<ApiResponse<AnswerExplanationResponse>> explainAnswer(
            @RequestBody AnswerExplanationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(aiService.explainAnswer(request)));
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Stream AI knowledge chat response over Server-Sent Events (SSE)")
    public SseEmitter streamChat(
            @RequestParam String message
    ) {
        return aiService.streamChatResponse(message);
    }
}
