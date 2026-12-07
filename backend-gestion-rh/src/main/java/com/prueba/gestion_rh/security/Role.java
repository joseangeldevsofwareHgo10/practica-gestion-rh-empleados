package com.prueba.gestion_rh.security;

public enum Role {
    RH_USER;

    public String authority() {
        return SecurityConstants.ROLE_PREFIX + name();
    }
}