
package com.careerpilot.ai.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.SessionAttributes;
import org.springframework.ai.session.SessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.careerpilot.ai.dto.ChatHistoryResponseDto;
import com.careerpilot.ai.dto.ChatMessageResponseDto;
import com.careerpilot.ai.dto.ConversationRequestDto;
import com.careerpilot.ai.dto.ConversationResponseDto;
import com.careerpilot.ai.dto.RenameConversationRequestDto;
import com.careerpilot.ai.entity.Conversation;
import com.careerpilot.ai.exception.ConversationNotFoundException;
import com.careerpilot.ai.repository.ConversationRepository;

@Service
@Transactional
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final SessionService sessionService;
    
    public ConversationService(
            ConversationRepository conversationRepository,
            SessionService sessionService) {

        this.conversationRepository = conversationRepository;
        this.sessionService = sessionService;
    }

    // Create a new conversation
    public ConversationResponseDto createConversation(
            ConversationRequestDto dto,
            Long userId) {

        boolean exists =
                conversationRepository.existsByUserIdAndConversationId(
                        userId,
                        dto.getConversationId()
                );

        if (exists) {
            throw new IllegalArgumentException(
                    "Conversation already exists"
            );
        }

        Conversation conversation = new Conversation(
                userId,
                dto.getConversationId(),
                dto.getTitle()
        );

        Conversation savedConversation = conversationRepository.save(conversation);

        String sessionId = userId + ":" + dto.getConversationId();

        sessionService.findOrCreate(
                CreateSessionRequest.builder()
                        .id(sessionId)
                        .metadata(SessionAttributes.PRINCIPAL_NAME, userId.toString())
                        .build()
        );

        return convertToResponseDto(savedConversation);
    }

    // Get all conversations belonging to a user
    @Transactional(readOnly = true)
    public List<ConversationResponseDto> getMyConversations(Long userId) {

        return conversationRepository
                .findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::convertToResponseDto)
                .toList();
    }

    // Get a specific conversation belonging to a user
    @Transactional(readOnly = true)
    public ConversationResponseDto getConversation(
            String conversationId,
            Long userId) {

        Conversation conversation =
                conversationRepository
                        .findByUserIdAndConversationId(
                                userId,
                                conversationId
                        )
                        .orElseThrow(() -> new ConversationNotFoundException("Conversation not found"));

        return convertToResponseDto(conversation);
    }

    // Delete a conversation metadata record
    public void deleteConversation(
            String conversationId,
            Long userId) {

        Conversation conversation =
                conversationRepository
                        .findByUserIdAndConversationId(
                                userId,
                                conversationId
                        )
                        .orElseThrow(() -> new ConversationNotFoundException("Conversation not found"));

        String sessionId = userId + ":" + conversationId;

        sessionService.delete(sessionId);
        conversationRepository.delete(conversation);
    }
    
    @Transactional(readOnly = true)
    public ChatHistoryResponseDto getChatHistory(
            String conversationId, Long userId) {

        conversationRepository
                .findByUserIdAndConversationId(userId, conversationId)
                .orElseThrow(() -> new ConversationNotFoundException(
                        "Conversation not found"));

        String sessionId = userId + ":" + conversationId;

        List<Message> messages = sessionService.getMessages(sessionId);

        List<ChatMessageResponseDto> history = messages.stream()
                .map(message -> new ChatMessageResponseDto(
                        message.getMessageType().name(),
                        message.getText()
                ))
                .toList();

        return new ChatHistoryResponseDto(conversationId, history);
    }

    public void updateConversationActivity(
            String conversationId, Long userId) {

        Conversation conversation =
                conversationRepository
                        .findByUserIdAndConversationId(userId, conversationId)
                        .orElseThrow(() -> new ConversationNotFoundException(
                                "Conversation not found"));

        conversation.setUpdatedAt(LocalDateTime.now());

        conversationRepository.save(conversation);
    }
    public void updateConversationTitle(
            String conversationId,
            Long userId,
            String title) {

        Conversation conversation = conversationRepository
                .findByUserIdAndConversationId(userId, conversationId)
                .orElseThrow(() ->
                        new ConversationNotFoundException("Conversation not found"));

        conversation.setTitle(title);
        conversation.setUpdatedAt(LocalDateTime.now());

        conversationRepository.save(conversation);
    }
    
    public ConversationResponseDto renameConversation(
            String conversationId,
            Long userId,
            RenameConversationRequestDto requestDto) {

        Conversation conversation = conversationRepository
                .findByUserIdAndConversationId(userId, conversationId)
                .orElseThrow(() ->
                        new ConversationNotFoundException("Conversation not found"));

        conversation.setTitle(requestDto.getTitle().trim());
        conversation.setUpdatedAt(LocalDateTime.now());

        Conversation updatedConversation =
                conversationRepository.save(conversation);

        return new ConversationResponseDto(
                updatedConversation.getId(),
                updatedConversation.getConversationId(),
                updatedConversation.getTitle(),
                updatedConversation.getCreatedAt(),
                updatedConversation.getUpdatedAt()
        );
    }
    
    // Convert Entity to Response DTO
    private ConversationResponseDto convertToResponseDto(
            Conversation conversation) {

        return new ConversationResponseDto(
                conversation.getId(),
                conversation.getConversationId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
}
