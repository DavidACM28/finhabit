package com.finhabit.backend.security;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class SecurityConstants {

    /**
     * Token expiration time in milliseconds.
     * (20 hours)
     */
    public static final long JWT_EXPIRATION_TOKEN = 72000000;

    /**
     * Secret string used to generate the JWT signing key.
     */
    private static final String SECRET_STRING =
            "clave_secreta_lazarus_technologies_incubadora_de_talento_laboratorio_03_david_alonso_castro_moreno";
    /**
     * Secret key used to sign and validate JWT tokens.
     */
    public static final SecretKey JWT_FIRMA =
            Keys.hmacShaKeyFor(
                    SECRET_STRING.getBytes(StandardCharsets.UTF_8)
            );
}