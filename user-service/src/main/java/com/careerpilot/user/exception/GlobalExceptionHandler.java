package com.careerpilot.user.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.careerpilot.user.dto.ErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ErrorResponseDto> handleEmailAlreadyExists(EmailAlreadyExistsException exception){

		ErrorResponseDto error=new ErrorResponseDto(exception.getMessage(),409);

		return ResponseEntity.status(HttpStatus.CONFLICT).body(error);

	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseDto> handleValidationErrors(MethodArgumentNotValidException exception){

		String message = exception.getBindingResult()
	            .getFieldErrors()
	            .get(0)
	            .getDefaultMessage();

		ErrorResponseDto error=new ErrorResponseDto(message,400);

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ErrorResponseDto> handleInvalidCredentials(
	        InvalidCredentialsException exception) {

	    ErrorResponseDto error = new ErrorResponseDto(
	            exception.getMessage(), 401);

	    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
	}

	@ExceptionHandler(IncorrectCurrentPasswordException.class)
	public ResponseEntity<ErrorResponseDto> handleIncorrectCurrentPassword(
	        IncorrectCurrentPasswordException exception) {

	    ErrorResponseDto error = new ErrorResponseDto(
	            exception.getMessage(),
	            HttpStatus.BAD_REQUEST.value()
	    );

	    return ResponseEntity.badRequest().body(error);
	}


	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ErrorResponseDto> handleUserNotFound(
	        UserNotFoundException exception) {

	    ErrorResponseDto error = new ErrorResponseDto(
	            exception.getMessage(),
	            HttpStatus.NOT_FOUND.value()
	    );

	    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}

}
