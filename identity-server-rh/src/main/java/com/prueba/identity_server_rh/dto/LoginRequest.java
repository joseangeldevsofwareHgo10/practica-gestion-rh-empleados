package com.prueba.identity_server_rh.dto;

import javax.validation.constraints.NotBlank;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Petición de inicio de sesión")
public record LoginRequest(
    @Schema(description = "Nombre de usuario", example = "jose", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank String username,

    @Schema(description = "Contraseña del usuario", example = "********", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank String password
) {}