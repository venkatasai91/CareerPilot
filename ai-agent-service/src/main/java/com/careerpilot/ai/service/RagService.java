package com.careerpilot.ai.service;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;

import com.careerpilot.ai.dto.RagChatResponseDto;

@Service
public class RagService {

    private final ChatClient chatClient;
    private final SessionService sessionService;
    private final VectorStoreService vectorStoreService;

    public RagService(
            ChatClient.Builder chatClientBuilder,
            SessionService sessionService,
            VectorStoreService vectorStoreService) {

        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build())
                .build();

        this.sessionService = sessionService;
        this.vectorStoreService = vectorStoreService;
    }

    public RagChatResponseDto generateAnswer(
            String question,
            String conversationId,
            Long userId) {

        // Step 1: Create a user-specific session ID
        String sessionId = userId + ":" + conversationId;

        // Step 2: Retrieve relevant document chunks
        List<Document> documents =
                vectorStoreService.searchSimilarDocuments(question);

        // Step 3: Prepare retrieved context
        StringBuilder context = new StringBuilder();

        List<String> sources = documents.stream()
                .map(document -> document.getMetadata().get("fileName"))
                .filter(fileName -> fileName != null)
                .map(Object::toString)
                .distinct()
                .toList();

        for (Document document : documents) {
            context.append(document.getText())
                    .append("\n\n");
        }

        // Step 4: Prepare system instructions
        String systemPrompt = """
                You are CareerPilot, an intelligent career assistant.

                Answer the user's question using the provided document context.

                Rules:
                1. Prioritize the information in the retrieved context.
                2. Do not invent facts or pretend information exists in the documents.
                3. If the context does not contain the answer, clearly say
                   that the available documents do not provide enough information.
                4. Give clear, structured and helpful answers.
                5. You may use conversation history to understand follow-up questions,
                   but do not treat previous answers as verified document evidence.

                Retrieved document context:

                %s
                """.formatted(
                        context.isEmpty()
                                ? "No relevant document context was found."
                                : context.toString());

        // Step 5: Generate the AI response
        String answer = chatClient.prompt()
                .system(systemPrompt)
                .user(question)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();

        // Step 6: Return the response
        return new RagChatResponseDto(
                conversationId,
                question,
                answer,
                sources,
                documents.size());
    }
}