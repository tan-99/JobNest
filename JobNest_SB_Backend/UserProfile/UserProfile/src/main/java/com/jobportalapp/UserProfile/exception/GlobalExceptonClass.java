package com.jobportalapp.UserProfile.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptonClass {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> validationExceptionHandler(MethodArgumentNotValidException ex) {
		Map<String, String> map = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(error -> {
			map.put(error.getField(), error.getDefaultMessage());
		});

		return new ResponseEntity<>(map, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(UserAlreadyExistException.class)
	public ResponseEntity<String> userAlreadyThere(UserAlreadyExistException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(DuplicateEmailException.class)
	public ResponseEntity<String> duplicateEmailHandler(DuplicateEmailException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT); // 409 Conflict
	}

	@ExceptionHandler(DuplicateUsernameException.class)
	public ResponseEntity<String> duplicateUsernameHandler(DuplicateUsernameException ex) {
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.CONFLICT); // 409 Conflict
	}
}
