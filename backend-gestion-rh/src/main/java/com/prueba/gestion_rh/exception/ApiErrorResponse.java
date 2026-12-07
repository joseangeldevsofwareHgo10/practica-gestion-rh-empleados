package com.prueba.gestion_rh.exception;

import java.util.List;

public record ApiErrorResponse(
	    String type,
	    String title,
	    int status,
	    String detail,
	    String instance,
	    String code,
	    List<ApiFieldError> errors) {

}
