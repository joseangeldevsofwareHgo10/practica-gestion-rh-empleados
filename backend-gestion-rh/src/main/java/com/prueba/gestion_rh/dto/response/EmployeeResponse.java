package com.prueba.gestion_rh.dto.response;

public record EmployeeResponse(
        Integer id,
        String firstName,
        String middleName,
        String lastName,
        String secondLastName,
        Integer age,
        String position,
        Boolean active) {

}
