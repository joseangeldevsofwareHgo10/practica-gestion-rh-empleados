package com.prueba.gestion_rh.exception;

public record ApiFieldError(
		   String field,
		    String code,
		    String message) {

}
