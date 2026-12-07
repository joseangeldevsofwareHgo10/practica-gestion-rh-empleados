package com.prueba.identity_server_rh.config;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtIssuerProperties(
    String issuer,
    List<String> audiences,
    Duration accessTokenTtl
) {
    public JwtIssuerProperties {
        audiences = audiences == null ? List.of() : List.copyOf(audiences);
        accessTokenTtl = accessTokenTtl == null ? Duration.ofMinutes(15) : accessTokenTtl;
    }
}