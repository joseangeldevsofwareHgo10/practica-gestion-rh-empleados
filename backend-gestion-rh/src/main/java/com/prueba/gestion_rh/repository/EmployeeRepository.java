package com.prueba.gestion_rh.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.dto.response.EmployeeSummary;
import com.prueba.gestion_rh.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
	
	@Query("""
            SELECT new com.prueba.gestion_rh.dto.response.EmployeeResponse(
                e.id,
                e.firstName,
                e.middleName,
                e.lastName,
                e.secondLastName,
                e.age,
                e.position,
                e.active
            )
            FROM Employee e
        """)
        List<EmployeeResponse> findAllEmployees();
	
	@Query("""
            SELECT new com.prueba.gestion_rh.dto.response.EmployeeResponse(
                e.id,
                e.firstName,
                e.middleName,
                e.lastName,
                e.secondLastName,
                e.age,
                e.position,
                e.active
            )
            FROM Employee e
            WHERE e.id=:id
        """)
      EmployeeResponse findAllEmployeeById(@Param("id") Integer id);
	
	@Query("""
		    SELECT new com.prueba.gestion_rh.dto.response.EmployeeResponse(
		        e.id,
		        e.firstName,
		        e.middleName,
		        e.lastName,
		        e.secondLastName,
		        e.age,
		        e.position,
		        e.active
		    )
		    FROM Employee e
		    WHERE
		        e.firstName LIKE CONCAT('%', :name, '%')
		        OR e.middleName LIKE CONCAT('%', :name, '%')
		        OR e.lastName LIKE CONCAT('%', :name, '%')
		        OR e.secondLastName LIKE CONCAT('%', :name, '%')
		""")
		List<EmployeeResponse> searchByName(@Param("name") String name);
    
    boolean existsByFirstNameAndMiddleNameAndLastNameAndSecondLastName(
            String firstName,
            String middleName,
            String lastName,
            String secondLastName
    );
    
    boolean existsById(
            Integer id
    );
}
