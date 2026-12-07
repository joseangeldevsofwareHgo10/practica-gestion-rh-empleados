package com.prueba.gestion_rh.controller;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.prueba.gestion_rh.config.openapi.responses.ApiBadRequest;
import com.prueba.gestion_rh.config.openapi.responses.ApiConflict;
import com.prueba.gestion_rh.config.openapi.responses.ApiNotFound;
import com.prueba.gestion_rh.dto.request.EmployeeCreateRequest;
import com.prueba.gestion_rh.dto.request.EmployeeUpdateRequest;
import com.prueba.gestion_rh.dto.response.EmployeeResponse;
import com.prueba.gestion_rh.service.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping(value = "/employees", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Employees", description = "Gestión de empleados")
public class EmployeeController {

	private final EmployeeService employeeService;

	
	@Operation(summary = "Crear empleados en lote")
	@ApiResponse(
	        responseCode = "201",
	        description = "Empleados creados exitosamente",
	        content = @Content(
	                mediaType = MediaType.APPLICATION_JSON_VALUE,
	                array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class))
	        )
	)
	@ApiBadRequest
	@ApiConflict
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<EmployeeResponse>> createEmployees(
			@RequestBody @NotEmpty List<@Valid EmployeeCreateRequest> requests) {
		List<EmployeeResponse> response = employeeService.createEmployees(requests);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	@Operation(
            summary = "Listar empleados",
            description = "Obtiene el listado completo de empleados."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Listado obtenido exitosamente",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class))
                    )
            )
    })
	@GetMapping
	public ResponseEntity<List<EmployeeResponse>> findAll(){
		return ResponseEntity.status(HttpStatus.OK).body(this.employeeService.findAll());
	}
	
	@Operation(
            summary = "Buscar empleado por ID",
            description = "Consulta los datos de un empleado a partir de su identificador numérico."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Empleado encontrado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmployeeResponse.class)
                    )
            )
    })
	@ApiNotFound
	@GetMapping("/{id}")
	public ResponseEntity<EmployeeResponse> findById(@PathVariable Integer id){
		return ResponseEntity.status(HttpStatus.OK).body(this.employeeService.findById(id));
	}
	
	@Operation(
            summary = "Eliminar empleado",
            description = "Elimina un empleado existente por su identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Empleado eliminado sin contenido")
    })
	@ApiNotFound
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Integer id){
		this.employeeService.delete(id);
		return ResponseEntity.noContent().build();
	}
	
	@Operation(
            summary = "Actualizar empleado",
            description = "Actualiza los datos de un empleado existente."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Empleado actualizado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EmployeeResponse.class)
                    )
            )
    })
	@ApiBadRequest
	@ApiNotFound
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<EmployeeResponse> update(@PathVariable Integer id,@RequestBody @Valid EmployeeUpdateRequest update){
		EmployeeResponse updated=this.employeeService.update(id, update);
		return ResponseEntity.ok(updated);
	}
	
	@Operation(
            summary = "Buscar empleados por nombre",
            description = "Filtra empleados cuyo nombre coincida con el criterio indicado."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Búsqueda completada",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class))
                    )
            )
    })
	@GetMapping("/search")
	public ResponseEntity<List<EmployeeResponse>> search(@RequestParam String name){
		return ResponseEntity.status(HttpStatus.OK).body(this.employeeService.searchByName(name));
	}
	
	@GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("usuario", jwt.getSubject(),
                      "roles", jwt.getClaim("roles"),
                      "expira", jwt.getExpiresAt());
    }
	
}
