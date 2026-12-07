package com.prueba.gestion_rh.service;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.entity.Employee;
import com.prueba.gestion_rh.exception.BusinessException;
import com.prueba.gestion_rh.exception.ResourceNotFoundException;
import com.prueba.gestion_rh.mapper.EmployeeMapper;
import com.prueba.gestion_rh.repository.EmployeeRepository;
import com.prueba.gestion_rh.support.EmployeeTestData;


@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl service;


    @Test
    void findAll_returnsList() {
        when(employeeRepository.findAllEmployees()).thenReturn(List.of(EmployeeTestData.response()));
        List<EmployeeResponse> result = service.findAll();
        assertEquals(1, result.size());
    }

    @Test
    void createEmployees_validRequest_savesAndReturnsResponse() {
        EmployeeCreateRequest request = EmployeeTestData.validCreateRequest();
        Employee entity = EmployeeTestData.employee();
        Employee saved = EmployeeTestData.employeeWithId(1);
        when(employeeMapper.toEntity(request)).thenReturn(entity);
        when(employeeRepository.saveAll(List.of(entity))).thenReturn(List.of(saved));
        when(employeeMapper.toResponse(saved)).thenReturn(EmployeeTestData.response());
        List<EmployeeResponse> result = service.createEmployees(List.of(request));
        assertEquals(1, result.size());
        verify(employeeRepository).saveAll(List.of(entity));
    }

    @Test
    void createEmployees_underage_throwsBusinessException() {
        List<EmployeeCreateRequest> requests = List.of(EmployeeTestData.underageCreateRequest());
        assertThrows(BusinessException.class, () -> service.createEmployees(requests));
        verify(employeeRepository, never()).saveAll(any());
    }

    @Test
    void createEmployees_duplicate_throwsBusinessException() {
        when(employeeRepository.existsByFirstNameAndMiddleNameAndLastNameAndSecondLastName(
                "Juan", "Carlos", "Perez", "Lopez")).thenReturn(true);
        List<EmployeeCreateRequest> requests = List.of(EmployeeTestData.validCreateRequest());
        assertThrows(BusinessException.class, () -> service.createEmployees(requests));
        verify(employeeRepository, never()).saveAll(any());
    }

    @Test
    void update_existingEmployee_updatesFieldsInUpperCase() {
        Employee employee = EmployeeTestData.employeeWithId(1);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponse(employee)).thenReturn(EmployeeTestData.response());
        service.update(1, EmployeeTestData.validUpdateRequest());
        assertEquals("MARIA", employee.getFirstName());
        assertEquals(40, employee.getAge());
        verify(employeeRepository).save(employee);
    }

    @Test
    void update_unknownId_throwsNotFound() {
        when(employeeRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.update(99, EmployeeTestData.validUpdateRequest()));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void update_underage_throwsBusinessException() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(EmployeeTestData.employeeWithId(1)));
        assertThrows(BusinessException.class,
                () -> service.update(1, EmployeeTestData.underageUpdateRequest()));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void delete_existingId_deletesEmployee() {
        Employee employee = EmployeeTestData.employeeWithId(1);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        service.delete(1);
        verify(employeeRepository).delete(employee);
    }

    @Test
    void delete_unknownId_throwsNotFound() {
        when(employeeRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.delete(99));
        verify(employeeRepository, never()).delete(any());
    }
}
