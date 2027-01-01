package com.careerpilot.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.careerpilot.ai.dto.RagChatRequestDto;
import com.careerpilot.ai.dto.RagChatResponseDto;
import com.careerpilot.ai.service.RagService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai/rag")
public class RagChatController {

    private final RagService ragService;

    public RagChatController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/chat")
    public ResponseEntity<RagChatResponseDto> chat(
            @Valid @RequestBody RagChatRequestDto request,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());

        RagChatResponseDto response = ragService.generateAnswer(
                request.getQuestion(),
                request.getConversationId(),
                userId
        );

        return ResponseEntity.ok(response);
    }
}