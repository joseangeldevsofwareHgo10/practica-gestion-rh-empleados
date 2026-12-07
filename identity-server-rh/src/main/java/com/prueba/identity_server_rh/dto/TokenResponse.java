package com.prueba.identity_server_rh.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con el token JWT emitido")
public record TokenResponse(
    @Schema(description = "Token JWT firmado con RS256", example = "eyJhbGciOiJSUzI1NiIs...")
    @JsonProperty("access_token") String accessToken,

    @Schema(description = "Tipo de token", example = "Bearer")
    @JsonProperty("token_type") String tokenType,

    @Schema(description = "Tiempo de expiración en segundos", example = "900")
    @JsonProperty("expires_in") long expiresIn
) {}