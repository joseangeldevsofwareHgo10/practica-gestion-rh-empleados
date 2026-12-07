package com.prueba.gestion_rh.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.entity.Employee;
import com.prueba.gestion_rh.support.EmployeeTestData;


import static com.prueba.gestion_rh.support.EmployeeTestData.employee;


@DataJpaTest
class EmployeeRepositoryTest {
	 
    @Autowired
    private EmployeeRepository repository;

    @Test
    void findAllEmployees_returnsSavedEmployees() {
        repository.save(EmployeeTestData.employee());
        List<EmployeeResponse> result = repository.findAllEmployees();
        assertEquals(1, result.size());
        assertEquals("JUAN", result.get(0).firstName());
    }

    @Test
    void findAllEmployeeById_existingId_returnsResponse() {
        Employee saved = repository.save(EmployeeTestData.employee());
        EmployeeResponse result = repository.findAllEmployeeById(saved.getId());
        assertEquals(saved.getId(), result.id());
        assertEquals("PEREZ", result.lastName());
    }

    @Test
    void findAllEmployeeById_unknownId_returnsNull() {
        assertNull(repository.findAllEmployeeById(999));
    }

    @Test
    void searchByName_matchingFragment_returnsEmployee() {
        repository.save(EmployeeTestData.employee());
        List<EmployeeResponse> result = repository.searchByName("PER");
        assertEquals(1, result.size());
    }

    @Test
    void searchByName_noMatch_returnsEmptyList() {
        repository.save(employee());
        assertTrue(repository.searchByName("ZZZ").isEmpty());
    }

    @Test
    void existsByFullName_sameNames_returnsTrue() {
        repository.save(employee());
        boolean exists = repository.existsByFirstNameAndMiddleNameAndLastNameAndSecondLastName(
                "JUAN", "CARLOS", "PEREZ", "LOPEZ");
        assertTrue(exists);
    }

    @Test
    void existsByFullName_differentNames_returnsFalse() {
        repository.save(employee());
        boolean exists = repository.existsByFirstNameAndMiddleNameAndLastNameAndSecondLastName(
                "JUAN", "CARLOS", "PEREZ", "OTRO");
        assertFalse(exists);
    }
}