package com.prueba.identity_server_rh.controller;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.prueba.identity_server_rh.config.JwtIssuerProperties;
import com.prueba.identity_server_rh.dto.LoginRequest;
import com.prueba.identity_server_rh.dto.TokenResponse;
import com.prueba.identity_server_rh.security.TokenConstants;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@EnableConfigurationProperties(JwtIssuerProperties.class)
@Tag(name = "Autenticación", description = "Emisión de tokens JWT para clientes y servicios")
public class AuthController {

	private final AuthenticationManager authManager;
    private final JwtEncoder jwtEncoder;
    private final RSAKey rsaKey;
    private final JwtIssuerProperties jwtProperties;

    public AuthController(
            AuthenticationManager authManager,
            JwtEncoder jwtEncoder,
            RSAKey rsaKey,
            JwtIssuerProperties jwtProperties) {
        this.authManager = authManager;
        this.jwtEncoder = jwtEncoder;
        this.rsaKey = rsaKey;
        this.jwtProperties = jwtProperties;
    }
    
    @Operation(
            summary = "Autenticar usuario y generar JWT",
            description = "Valida credenciales y emite un access token firmado con RS256 para consumir recursos protegidos."
        )
        @ApiResponses({
            @ApiResponse(
                responseCode = "200",
                description = "Token JWT generado correctamente",
                content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = TokenResponse.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Solicitud inválida o campos faltantes",
                content = @Content
            ),
            @ApiResponse(
                responseCode = "401",
                description = "Credenciales incorrectas o no autorizadas",
                content = @Content
            )
        })
        @SecurityRequirements // Marca explícitamente que /auth/login no exige Bearer token previo
        @PostMapping(
            value = "${app.security.endpoints.login:/auth/login}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
        )
        public TokenResponse login(
                @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Credenciales de acceso del usuario",
                    required = true,
                    content = @Content(schema = @Schema(implementation = LoginRequest.class))
                )
                @Valid @RequestBody LoginRequest req) {

            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.username(), req.password()));

            Instant now = Instant.now();
            Instant expiresAt = now.plus(jwtProperties.accessTokenTtl());

            List<String> roles = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(authority -> authority.startsWith(TokenConstants.ROLE_PREFIX)
                            ? authority.substring(TokenConstants.ROLE_PREFIX.length())
                            : authority)
                    .collect(Collectors.toList());

            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .issuer(jwtProperties.issuer())
                    .subject(auth.getName())
                    .audience(jwtProperties.audiences())
                    .issuedAt(now)
                    .expiresAt(expiresAt)
                    .claim(TokenConstants.CLAIM_ROLES, roles)
                    .build();

            JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
            String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

            return new TokenResponse(
                    token,
                    TokenConstants.TOKEN_TYPE_BEARER,
                    jwtProperties.accessTokenTtl().toSeconds()
            );
        }

        @Operation(hidden = true)
        @GetMapping("${app.security.endpoints.jwks:/.well-known/jwks.json}")
        public Map<String, Object> jwks() {
            return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
        }
}