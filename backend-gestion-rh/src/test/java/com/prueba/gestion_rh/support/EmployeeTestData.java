package com.prueba.gestion_rh.support;

import java.time.LocalDate;
import java.util.List;

import com.prueba.gestion_rh.dto.request.EmployeeBatchRequest;
import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.request.EmployeeUpdateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.entity.Employee;
import com.prueba.gestion_rh.entity.Gender;


public final class EmployeeTestData {

    private EmployeeTestData() {
    }

    public static EmployeeCreateRequest validCreateRequest() {
        return new EmployeeCreateRequest(
                "Juan", "Carlos", "Perez", "Lopez",
                30, Gender.MALE, LocalDate.of(1995, 5, 20), "Desarrollador");
    }

    public static EmployeeCreateRequest underageCreateRequest() {
        return new EmployeeCreateRequest(
                "Pedro", "Luis", "Ramirez", "Soto",
                17, Gender.MALE, LocalDate.of(2009, 1, 10), "Becario");
    }

    public static EmployeeBatchRequest validBatchRequest() {
        return new EmployeeBatchRequest(List.of(validCreateRequest()));
    }

    public static EmployeeBatchRequest emptyBatchRequest() {
        return new EmployeeBatchRequest(List.of());
    }

    public static EmployeeBatchRequest underageBatchRequest() {
        return new EmployeeBatchRequest(List.of(underageCreateRequest()));
    }

    public static EmployeeUpdateRequest validUpdateRequest() {
        return new EmployeeUpdateRequest(
                "maria", "elena", "gomez", "ruiz",
                40, Gender.FEMALE, LocalDate.of(1986, 3, 10), "Arquitecta", true);
    }
    public static EmployeeUpdateRequest underageUpdateRequest() {
        return new EmployeeUpdateRequest(
                null, null, null, null,
                17, null, null, null, null);
    }

    public static Employee employee() {
        return Employee.builder()
                .firstName("JUAN")
                .middleName("CARLOS")
                .lastName("PEREZ")
                .secondLastName("LOPEZ")
                .age(30)
                .gender(Gender.MALE)
                .birthDate(LocalDate.of(1995, 5, 20))
                .position("Desarrollador")
                .active(true)
                .build();
    }

    public static Employee employeeWithId(Integer id) {
        Employee e = employee();
        e.setId(id);
        return e;
    }
    public static EmployeeResponse response() {
        return new EmployeeResponse(
                1, "JUAN", "CARLOS", "PEREZ", "LOPEZ",
                30, "Desarrollador", true);
    }
}