package com.careerpilot.ai.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ConversationNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleConversationNotFound(
	        ConversationNotFoundException ex) {

	    Map<String, Object> error = Map.of(
	            "message", ex.getMessage(),
	            "status", HttpStatus.NOT_FOUND.value()
	    );

	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgumentException(
	        IllegalArgumentException ex) {

	    return ResponseEntity
	            .status(HttpStatus.BAD_REQUEST)
	            .body(ex.getMessage());
	}
	
}
