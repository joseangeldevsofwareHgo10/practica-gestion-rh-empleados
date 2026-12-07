package com.prueba.gestion_rh.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.request.EmployeeUpdateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.entity.Employee;
import com.prueba.gestion_rh.exception.BusinessException;
import com.prueba.gestion_rh.exception.DuplicateResourceException;
import com.prueba.gestion_rh.exception.ErrorCode;
import com.prueba.gestion_rh.exception.ResourceNotFoundException;
import com.prueba.gestion_rh.mapper.EmployeeMapper;
import com.prueba.gestion_rh.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

	private final EmployeeRepository employeeRepository;

    private final EmployeeMapper employeeMapper;
    
    @Transactional(readOnly = true)
	@Override
	public List<EmployeeResponse> findAll() {
		return this.employeeRepository.findAllEmployees();
	}

    @Transactional(readOnly = true)
	@Override
	public EmployeeResponse findById(Integer id) {
		return this.employeeRepository.findAllEmployeeById(id);
	}

	@Override
	public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
		return null;
	}

	@Transactional
	@Override
	public List<EmployeeResponse> createEmployees(List<EmployeeCreateRequest> requests) {
		
		for(EmployeeCreateRequest req:requests) {
			if (req.age() < 18) {
			    throw new BusinessException(
			        ErrorCode.EMPLOYEE_INVALID_AGE
			    );
			}
			if(employeeRepository.existsByFirstNameAndMiddleNameAndLastNameAndSecondLastName(
					req.firstName(),
					req.middleName(),
					req.lastName(),
					req.secondLastName())) {
				 throw new DuplicateResourceException(
					        ErrorCode.EMPLOYEE_ALREADY_EXISTS
						 );
			}
		}
		List<Employee> employees = requests.stream()
                .map(employeeMapper::toEntity)
                .collect(Collectors.toList());
        List<Employee> savedEmployees =
                employeeRepository.saveAll(employees);
        return savedEmployees.stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
	}

	@Transactional
	@Override
	public EmployeeResponse update(Integer id, EmployeeUpdateRequest request) {
		Employee employee= this.employeeRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException(
				ErrorCode.EMPLOYEE_NOT_FOUND
				));
		if (request.age() < 18) {
		    throw new BusinessException(
		        ErrorCode.EMPLOYEE_INVALID_AGE
		    );
		}
		if (request.firstName() != null) {
	        employee.setFirstName(request.firstName().toUpperCase());
	    }
	    if (request.middleName() != null) {
	        employee.setMiddleName(request.middleName().toUpperCase());
	    }
	    if (request.lastName() != null) {
	        employee.setLastName(request.lastName().toUpperCase());
	    }
	    if (request.secondLastName() != null) {
	        employee.setSecondLastName(request.secondLastName().toUpperCase());
	    }
	    if (request.age() != null) {
	        employee.setAge(request.age());
	    }
	    if (request.birthDate() != null) {
	        employee.setBirthDate(request.birthDate());
	    }
	    if (request.active() != null) {
	        employee.setActive(request.active());
	    }
	    if (request.gender() != null) {
	        employee.setGender(request.gender());
	    }
	    Employee saved = employeeRepository.save(employee);
	    return employeeMapper.toResponse(saved);
	}

	@Override
	public void delete(Integer id) {
		Employee employee= this.employeeRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException(
				ErrorCode.EMPLOYEE_NOT_FOUND
				));
		this.employeeRepository.delete(employee);
	}

	@Override
	public List<EmployeeResponse> searchByName(String name) {
		return this.employeeRepository.searchByName(name);
	}
}
