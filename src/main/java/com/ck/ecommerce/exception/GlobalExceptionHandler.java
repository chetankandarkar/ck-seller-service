package com.ck.ecommerce.exception;

import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.ck.ecommerce.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Invalid input or request parameters.
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	/**
	 * Seller mobile mismatch or insufficient permission.
	 */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(AccessDeniedException ex) {

		return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
	}

	/**
	 * Authentication failure.
	 */
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiResponse<Object>> handleAuthenticationException(AuthenticationException ex) {

		return buildResponse(HttpStatus.UNAUTHORIZED, "Authentication failed");
	}

	/**
	 * DTO validation errors using @Valid.
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {

		String message = ex.getBindingResult().getFieldErrors().stream().map(error -> error.getDefaultMessage())
				.filter(Objects::nonNull).collect(Collectors.joining(", "));

		return buildResponse(HttpStatus.BAD_REQUEST, message.isBlank() ? "Invalid request data" : message);
	}

	/**
	 * Invalid or malformed JSON request body.
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Object>> handleInvalidJsonException(HttpMessageNotReadableException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid request body");
	}

	/**
	 * Invalid request parameter type.
	 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Object>> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {

		return buildResponse(HttpStatus.BAD_REQUEST, "Invalid value for parameter: " + ex.getName());
	}

	/**
	 * Endpoint or static resource not found.
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleNotFoundException(NoResourceFoundException ex) {

		return buildResponse(HttpStatus.NOT_FOUND, "Requested resource not found");
	}

	/**
	 * Handle all other unexpected exceptions.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {

		return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later");
	}

	/**
	 * Common response builder for every exception.
	 */
	private ResponseEntity<ApiResponse<Object>> buildResponse(HttpStatus httpStatus, String message) {

		ApiResponse<Object> response = new ApiResponse<>(false, message, null);

		return ResponseEntity.status(httpStatus).body(response);
	}
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleResourceNotFoundException(
	        ResourceNotFoundException ex) {

	    return buildResponse(
	            HttpStatus.NOT_FOUND,
	            ex.getMessage()
	    );
	}
}