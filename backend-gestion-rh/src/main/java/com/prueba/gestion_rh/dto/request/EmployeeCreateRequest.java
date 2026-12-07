package com.prueba.gestion_rh.dto.request;

import java.time.LocalDate;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

import com.prueba.gestion_rh.entity.Gender;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos requeridos para registrar un empleado")
public record EmployeeCreateRequest(
		
			@Schema(description = "Nombre completo del empleado", example = "Ana", maxLength = 100)
			@NotBlank
	        @Size(max = 100)
	        String firstName,

	        @Schema(description = "Segundo Nombre del empleado", example = "López", maxLength = 100)
	        @Size(max = 100)
	        String middleName,

	        @Schema(description = "Primer Apellido empleado", example = "Martinez", maxLength = 100)
	        @NotBlank
	        @Size(max = 100)
	        String lastName,

	        @Schema(description = "Primer Apellido empleado", example = "Gonzalez", maxLength = 100)
	        @Size(max = 100)
	        String secondLastName,

	        @Schema(description = "Edad del empleado minimo de edad (18)", example = "18", minimum = "18")
	        @NotNull
	        @Positive
	        Integer age,

	        @Schema(description = "Genero", example = "M")
	        @NotNull
	        Gender gender,

	        @Schema(description = "Fecha de nacimiento yyyy-MM-dd", example = "1995-01-10")
	        @NotNull
	        LocalDate birthDate,

	        @Schema(description = "Puesto", example = "Analista de Datos", minimum = "100")
	        @NotBlank
	        @Size(max = 150)
	        String position) {

}
