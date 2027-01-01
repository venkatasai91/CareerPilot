package com.careerpilot.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpilot.ai.dto.ChatRequestDto;
import com.careerpilot.ai.security.AuthenticatedUserPrincipal;
import com.careerpilot.ai.service.AiChatService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private final AiChatService aiChatService;

    public AiChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<String> chat(
            @Valid @RequestBody ChatRequestDto request,
            @RequestHeader("Authorization") String authorizationHeader) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        String response = aiChatService.generateResponse(
                request.getMessage(),
                request.getConversationId(),
                principal.getId(),
                authorizationHeader
        );

        return ResponseEntity.ok(response);
    }
}