package com.prueba.gestion_rh.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.entity.Employee;

@Component
public class EmployeeMapper {

    // Request -> Entity
    public Employee toEntity(EmployeeCreateRequest request) {
        Employee employee = new Employee();

        employee.setFirstName(request.firstName().toUpperCase());
        employee.setMiddleName(request.middleName().toUpperCase());
        employee.setLastName(request.lastName().toUpperCase());
        employee.setSecondLastName(request.secondLastName().toUpperCase());
        employee.setAge(request.age());
        employee.setGender(request.gender());
        employee.setBirthDate(request.birthDate());
        employee.setPosition(request.position().toUpperCase());

        employee.setHireDate(LocalDateTime.now());
        employee.setActive(true);

        return employee;
    }

    // Entity -> Response
    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getLastName(),
                employee.getSecondLastName(),
                employee.getAge(),
                employee.getPosition(),
                employee.getActive()
        );
    }
}