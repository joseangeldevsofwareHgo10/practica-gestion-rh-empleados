package com.prueba.gestion_rh.exception;

import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(ConstraintViolationException ex,
			HttpServletRequest request) {

		List<ApiFieldError> errors = ex.getConstraintViolations().stream()
				.map(violation -> 
				new ApiFieldError(extractFieldName(violation), 
						extractErrorCode(violation),
						violation.getMessage()))
				.collect(Collectors.toList());
		return buildResponse(ApiErrorType.VALIDATION_ERROR, request, errors);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
			HttpServletRequest request) {

		 List<ApiFieldError> errors = ex.getBindingResult() .getFieldErrors()
		 .stream() .map(error -> new ApiFieldError( error.getField(), error.getCode(),
		 error.getDefaultMessage() )) .collect(Collectors.toList());
		
		return buildResponse(ApiErrorType.VALIDATION_ERROR, request, errors);
	}
	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ApiErrorResponse> handleDuplicateResources(DuplicateResourceException ex, 
			HttpServletRequest request) {
		
		ErrorCode errorCode = ex.getErrorCode();
		
		return buildResponse(HttpStatus.CONFLICT, errorCode, 
				errorCode.getMessageKey(), request, List.of());
	}
	
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException ex, 
			HttpServletRequest request) {
		
		ErrorCode errorCode = ex.getErrorCode();
		
		return buildResponse(HttpStatus.BAD_REQUEST, errorCode, 
				errorCode.getMessageKey(), request, List.of());
	}
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleBusiness(ResourceNotFoundException ex, 
			HttpServletRequest request) {
		
		ErrorCode errorCode = ex.getErrorCode();
		
		return buildResponse(HttpStatus.NOT_FOUND, errorCode, 
				errorCode.getMessageKey(), request, List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleInternalServerError(
	        Exception ex,
	        HttpServletRequest request) {

	    ApiErrorResponse body = ApiErrorType.INTERNAL_ERROR.toResponse(request.getRequestURI());
	    
	    return ResponseEntity
	            .status(HttpStatus.INTERNAL_SERVER_ERROR)
	            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
	            .body(body);
	}
	
    private ResponseEntity<ApiErrorResponse> buildResponse(
            ApiErrorType errorType,
            HttpServletRequest request,
            List<ApiFieldError> errors) {

        ApiErrorResponse body = errorType.toResponse(request.getRequestURI(), errors);

        return ResponseEntity
            .status(errorType.getStatus())
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(body);
    }
    
	private String extractFieldName(ConstraintViolation<?> violation) {
		String path = violation.getPropertyPath().toString();
		int firstDotIndex = path.indexOf('.');
		return (firstDotIndex != -1) ? path.substring(firstDotIndex + 1) : path;
	}

	private String extractErrorCode(ConstraintViolation<?> violation) {
		return violation.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName();
	}

	private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, ErrorCode errorCode, String detail,
			HttpServletRequest request, List<ApiFieldError> errors) {

		ApiErrorResponse response = new ApiErrorResponse("about:blank", 
				status.getReasonPhrase(), status.value(),
				detail, request.getRequestURI(), errorCode.getCode(), errors);

		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(response);
	}
}
