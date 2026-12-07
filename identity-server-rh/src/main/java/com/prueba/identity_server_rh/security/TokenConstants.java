package com.prueba.identity_server_rh.security;

public final class TokenConstants {

    public static final String ROLE_PREFIX = "ROLE_";
    public static final String CLAIM_ROLES = "roles";
    public static final String TOKEN_TYPE_BEARER = "Bearer";

    public static final String FIELD_ACCESS_TOKEN = "access_token";
    public static final String FIELD_TOKEN_TYPE = "token_type";
    public static final String FIELD_EXPIRES_IN = "expires_in";

    private TokenConstants() {
    }
}