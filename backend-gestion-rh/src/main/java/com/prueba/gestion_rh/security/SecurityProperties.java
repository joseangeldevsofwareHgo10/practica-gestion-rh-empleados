package com.prueba.gestion_rh.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(
        String employeesPath,
        String employeesRole,
        List<String> permitAllPaths
) {
    public SecurityProperties {

        employeesRole = (employeesRole == null || employeesRole.isBlank())
                ? Role.RH_USER.name()
                : employeesRole.trim();

        permitAllPaths = (permitAllPaths == null)
                ? List.of()
                : permitAllPaths.stream()
                        .map(String::trim)
                        .filter(s -> !s.isBlank())
                        .toList();
    }

    public String[] permitAllArray() {
        return permitAllPaths.toArray(String[]::new);
    }
}