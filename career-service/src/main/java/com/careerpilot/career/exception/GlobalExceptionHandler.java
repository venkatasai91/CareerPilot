package com.careerpilot.career.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.careerpilot.career.dto.ErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(JobNotFoundException.class)
	public ResponseEntity<ErrorResponseDto> handleJobNotFound(JobNotFoundException exception){

		ErrorResponseDto error = new ErrorResponseDto(
	            exception.getMessage(),
	            HttpStatus.NOT_FOUND.value()
	    );

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);

	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseDto> handleValidationErrors(
	        MethodArgumentNotValidException exception) {

	    String message = exception.getBindingResult()
	            .getFieldErrors()
	            .stream()
	            .map(error -> error.getDefaultMessage())
	            .collect(Collectors.joining(", "));

	    ErrorResponseDto error = new ErrorResponseDto(
	            message,
	            HttpStatus.BAD_REQUEST.value()
	    );

	    return ResponseEntity.badRequest().body(error);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponseDto> handleIllegalArgument(
	        IllegalArgumentException exception) {

	    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	            .body(new ErrorResponseDto(
	                    exception.getMessage(), 400));
	}

	@ExceptionHandler(ApplicationNotFoundException.class)
	public ResponseEntity<ErrorResponseDto> handleApplicationNotFound(
	        ApplicationNotFoundException exception) {

	    return ResponseEntity.status(HttpStatus.NOT_FOUND)
	            .body(new ErrorResponseDto(
	                    exception.getMessage(),
	                    HttpStatus.NOT_FOUND.value()));
	}

}
