package com.prueba.gestion_rh.mapper;


import static com.prueba.gestion_rh.support.EmployeeTestData.employeeWithId;
import static com.prueba.gestion_rh.support.EmployeeTestData.validCreateRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.entity.Employee;


class EmployeeMapperTest {

	private EmployeeMapper mapper;

	@BeforeEach
    void setUp() {
		mapper = new EmployeeMapper();
    }

    @Test
    void toEntity_copiesRequestFields() {
        EmployeeCreateRequest request = validCreateRequest();
        Employee entity = mapper.toEntity(request);
        assertNull(entity.getId());
        assertEquals(request.age(), entity.getAge());
        assertEquals(request.gender(), entity.getGender());
        assertEquals(request.birthDate(), entity.getBirthDate());
        assertEquals(request.position(), entity.getPosition());
    }

    @Test
    void toResponse_copiesEntityFields() {
        Employee entity = employeeWithId(1);
        EmployeeResponse response = mapper.toResponse(entity);
        assertEquals(1, response.id());
        assertEquals("JUAN", response.firstName());
        assertEquals("PEREZ", response.lastName());
        assertEquals(30, response.age());
        assertEquals("Desarrollador", response.position());
        assertEquals(true, response.active());
    }
}