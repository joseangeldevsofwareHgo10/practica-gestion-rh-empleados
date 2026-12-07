package com.prueba.gestion_rh.exception;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;

public enum ApiErrorType {

    VALIDATION_ERROR(
    	"https://gestion-rh.com/errors/validation-error",
        "Validation Error",
        HttpStatus.BAD_REQUEST,
        "One or more fields contain invalid values",
        "VALIDATION_ERROR"
    ),
    INTERNAL_ERROR(
    		"https://gestion-rh.com/errors/validation-error",
        "Internal Server Error",
        HttpStatus.INTERNAL_SERVER_ERROR,
        "An unexpected error occurred while processing the request",
        "INTERNAL_ERROR"
    );

    private final String type;
    private final String title;
    private final HttpStatus status;
    private final String defaultDetail;
    private final String errorCode;

    ApiErrorType(String type, String title, HttpStatus status, String defaultDetail, String errorCode) {
        this.type = type;
        this.title = title;
        this.status = status;
        this.defaultDetail = defaultDetail;
        this.errorCode = errorCode;
    }

    public ApiErrorResponse toResponse(String rawInstanceUri, List<ApiFieldError> rawErrors){
        String safeInstance = sanitizeUri(rawInstanceUri);
        
        List<ApiFieldError> safeErrors = (this == INTERNAL_ERROR || rawErrors == null)
                ? List.of()
                : rawErrors.stream().map(this::sanitizeFieldError).toList();

        return new ApiErrorResponse(
            this.type,
            this.title,
            this.status.value(),
            this.defaultDetail,
            safeInstance,
            this.errorCode,
            safeErrors
        );
    }

    public ApiErrorResponse toResponse(String rawInstanceUri) {
        return toResponse(rawInstanceUri, List.of());
    }

    private String sanitizeUri(String uri) {
        if (uri == null) return "";
        return uri.replaceAll("[^a-zA-Z0-9/_-]", "");
    }

    private ApiFieldError sanitizeFieldError(ApiFieldError error) {
        String cleanField = error.field().contains(".")
                ? error.field().substring(error.field().lastIndexOf('.') + 1)
                : error.field();
        
        // Abstrae el código interno de Jakarta ("NotBlank" -> "INVALID_VALUE")
        return new ApiFieldError(cleanField, "INVALID_VALUE", error.message());
    }

    public HttpStatus getStatus() {
        return status;
    }
}