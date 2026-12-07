package com.prueba.identity_server_rh.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityAuthProperties(
        List<String> permitAllPaths,
        int bcryptStrength,
        SeedUser user
) {


    public SecurityAuthProperties {

        bcryptStrength = bcryptStrength <= 0 ? 10 : bcryptStrength;
    }

    public record SeedUser(String username, String password) {}
}