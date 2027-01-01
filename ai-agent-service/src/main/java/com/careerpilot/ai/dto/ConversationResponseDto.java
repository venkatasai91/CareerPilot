package com.careerpilot.ai.dto;

import java.time.LocalDateTime;

public class ConversationResponseDto {

	private Long id;
	private String conversationId;
	private String title;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	
	
	public ConversationResponseDto(Long id, String conversationId, String title, LocalDateTime createdAt,
			LocalDateTime updatedAt) {
		
		this.id = id;
		this.conversationId = conversationId;
		this.title = title;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}


	public Long getId() {
		return id;
	}


	public String getConversationId() {
		return conversationId;
	}


	public String getTitle() {
		return title;
	}


	public LocalDateTime getCreatedAt() {
		return createdAt;
	}


	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
	
	
	
	
}
