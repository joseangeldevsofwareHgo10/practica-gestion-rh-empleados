package com.prueba.gestion_rh.service;

import java.util.List;

import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.request.EmployeeUpdateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;

public interface EmployeeService {

    List<EmployeeResponse> findAll();

    EmployeeResponse findById(Integer id);
    
    
    List<EmployeeResponse> searchByName(
            String name
    );

    EmployeeResponse createEmployee(
            EmployeeCreateRequest request);
    
    List<EmployeeResponse> createEmployees(
            List<EmployeeCreateRequest> requests
    );

    EmployeeResponse update(
            Integer id,
            EmployeeUpdateRequest request);

    void delete(Integer id);

}