
package com.careerpilot.ai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpilot.ai.dto.ChatHistoryResponseDto;
import com.careerpilot.ai.dto.ConversationRequestDto;
import com.careerpilot.ai.dto.ConversationResponseDto;
import com.careerpilot.ai.dto.RenameConversationRequestDto;
import com.careerpilot.ai.security.AuthenticatedUserPrincipal;
import com.careerpilot.ai.service.ConversationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ai/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(
            ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    // Create conversation
    @PostMapping
    public ResponseEntity<ConversationResponseDto> createConversation(
            @Valid @RequestBody ConversationRequestDto dto) {

        Long userId = getAuthenticatedUserId();

        ConversationResponseDto response =
                conversationService.createConversation(dto, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all conversations of logged-in user
    @GetMapping
    public ResponseEntity<List<ConversationResponseDto>> getMyConversations() {

        Long userId = getAuthenticatedUserId();

        return ResponseEntity.ok(
                conversationService.getMyConversations(userId)
        );
    }

    // Get conversation by ID
    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationResponseDto> getConversation(
            @PathVariable String conversationId) {

        Long userId = getAuthenticatedUserId();

        return ResponseEntity.ok(
                conversationService.getConversation(conversationId, userId)
        );
    }

    // Delete conversation
    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable String conversationId) {

        Long userId = getAuthenticatedUserId();

        conversationService.deleteConversation(conversationId, userId);

        return ResponseEntity.noContent().build();
    }

    // Get authenticated user's ID
    private Long getAuthenticatedUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        AuthenticatedUserPrincipal principal =
                (AuthenticatedUserPrincipal) authentication.getPrincipal();

        return principal.getId();
    }
    
 // Get conversation chat history
    @GetMapping("/{conversationId}/history")
    public ResponseEntity<ChatHistoryResponseDto> getChatHistory(
            @PathVariable String conversationId) {

        Long userId = getAuthenticatedUserId();

        return ResponseEntity.ok(
                conversationService.getChatHistory(conversationId, userId)
        );
    }
    
    
    @PutMapping("/{conversationId}")
    public ResponseEntity<ConversationResponseDto> renameConversation(
            @PathVariable String conversationId,
            @Valid @RequestBody RenameConversationRequestDto requestDto) {

        Long userId = getAuthenticatedUserId();

        ConversationResponseDto response =
                conversationService.renameConversation(
                        conversationId, userId, requestDto);

        return ResponseEntity.ok(response);
    }
}
