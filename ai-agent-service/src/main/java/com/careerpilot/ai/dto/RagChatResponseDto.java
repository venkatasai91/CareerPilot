package com.careerpilot.ai.dto;

import java.util.List;

public class RagChatResponseDto {

    private String conversationId;
    private String question;
    private String answer;
    private List<String> sources;
    private int retrievedChunks;

    public RagChatResponseDto() {
    }

    public RagChatResponseDto(String conversationId, String question,
                              String answer, List<String> sources,
                              int retrievedChunks) {
        this.conversationId = conversationId;
        this.question = question;
        this.answer = answer;
        this.sources = sources;
        this.retrievedChunks = retrievedChunks;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<String> getSources() {
        return sources;
    }

    public void setSources(List<String> sources) {
        this.sources = sources;
    }

    public int getRetrievedChunks() {
        return retrievedChunks;
    }

    public void setRetrievedChunks(int retrievedChunks) {
        this.retrievedChunks = retrievedChunks;
    }
}