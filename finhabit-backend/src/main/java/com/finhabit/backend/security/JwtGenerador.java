package com.finhabit.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtGenerador {

    public String generarToken(Authentication authentication) {

        String username = authentication.getName();

        Date tiempoActual = new Date();

        Date expiracionToken =
                new Date(tiempoActual.getTime() +
                        SecurityConstants.JWT_EXPIRATION_TOKEN);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(expiracionToken)
                .signWith(SignatureAlgorithm.HS512,
                        SecurityConstants.JWT_FIRMA)
                .compact();
    }

    public String obtenerUsernameDeJwt(String token) {

        JwtParser parser = Jwts.parserBuilder()
                .setSigningKey(SecurityConstants.JWT_FIRMA)
                .build();

        Claims claims = parser.parseClaimsJws(token).getBody();

        return claims.getSubject();
    }

    public Boolean ValidarToken(String token) {

        try {

            JwtParser parser = Jwts.parserBuilder()
                    .setSigningKey(SecurityConstants.JWT_FIRMA)
                    .build();

            parser.parseClaimsJws(token);

            return true;

        } catch (Exception e) {

            return false;
        }
    }
}