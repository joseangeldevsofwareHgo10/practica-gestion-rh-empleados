package com.prueba.gestion_rh.exception;

public enum ErrorCode {

	EMPLOYEE_ALREADY_EXISTS("EMPLOYEE_ALREADY_EXISTS", "error.employee.already.exists"),
	EMPLOYEE_NOT_FOUND("EMPLOYEE_NOT_FOUND", "error.employee.not.found"),
	EMPLOYEE_INVALID_STATE("EMPLOYEE_INVALID_STATE", "error.employee.invalid.state"),
	EMPLOYEE_INVALID_AGE("EMPLOYEE_INVALID_AGE", "error.employee.invalid.age"),
	VALIDATION_ERROR("VALIDATION_ERROR", "error.validation");

	private final String code;
	private final String messageKey;

	ErrorCode(String code, String messageKey) {
		this.code = code;
		this.messageKey = messageKey;
	}

	public String getCode() {
		return code;
	}

	public String getMessageKey() {
		return messageKey;
	}
}
