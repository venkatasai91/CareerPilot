package com.careerpilot.ai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import com.careerpilot.ai.mcp.McpRequestAuthorizationContext;

@Service
public class AiChatService {

    private final ChatClient chatClient;
    private final ChatClient titleChatClient;
    private final SessionService sessionService;
    private final ConversationService conversationService;

    public AiChatService(
            ChatClient.Builder chatClientBuilder,
            ChatModel chatModel,
            SessionService sessionService,
            ConversationService conversationService,
            SyncMcpToolCallbackProvider mcpToolCallbackProvider) {

        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build()
                )
                .defaultToolCallbacks(
                        mcpToolCallbackProvider.getToolCallbacks()
                )
                .build();

        this.titleChatClient = ChatClient.builder(chatModel).build();

        this.sessionService = sessionService;
        this.conversationService = conversationService;
    }

    public String generateResponse(
            String message,
            String conversationId,
            Long userId,
            String authorizationHeader) {

        String sessionId = userId + ":" + conversationId;

        McpRequestAuthorizationContext.setAuthorization(
                authorizationHeader
        );

        try {

            boolean isFirstMessage =
                    sessionService.getMessages(sessionId).isEmpty();

            String response = chatClient.prompt()
                    .user(message)
                    .advisors(SessionAdvisors.session(sessionId))
                    .call()
                    .content();

            if (isFirstMessage) {

                String title = generateConversationTitle(message);

                conversationService.updateConversationTitle(
                        conversationId,
                        userId,
                        title
                );
            }

            conversationService.updateConversationActivity(
                    conversationId,
                    userId
            );

            return response;

        } finally {

            McpRequestAuthorizationContext.clear();
        }
    }

    private String generateConversationTitle(String message) {

        String prompt = """
                Generate a short and meaningful title for this conversation.

                Rules:
                - Use 3 to 6 words.
                - Return only the title.
                - Do not use quotation marks.
                - Do not explain your answer.

                User's first message:
                %s
                """.formatted(message);

        return titleChatClient.prompt()
                .user(prompt)
                .call()
                .content()
                .trim();
    }
}