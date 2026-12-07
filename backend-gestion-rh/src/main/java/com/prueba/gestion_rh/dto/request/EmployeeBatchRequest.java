package com.prueba.gestion_rh.dto.request;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

public record EmployeeBatchRequest(
		 @NotEmpty(message = "La lista de empleados no puede estar vacía")
		 List<@Valid EmployeeCreateRequest> requests) {

}
