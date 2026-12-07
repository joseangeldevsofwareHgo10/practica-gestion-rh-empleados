package com.prueba.gestion_rh.dto.request;

import java.time.LocalDate;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

import com.prueba.gestion_rh.entity.Gender;

public record EmployeeUpdateRequest(
        @Size(max = 100)
        String firstName,
        @Size(max = 100)
        String middleName,
        @Size(max = 100)
        String lastName,
        @Size(max = 100)
        String secondLastName,
        @Positive
        Integer age,
        Gender gender,
        LocalDate birthDate,
        @Size(max = 150)
        String position,
        Boolean active) {

}
