package lk.epola.user.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lk.epola.user.model.User;

/**
 * Creates the sign-in token. The api-gateway checks the same signature using the
 * same secret, then passes the user id and role on to the services.
 */
@Service
public class JwtService {

    private static final Duration VALID_FOR = Duration.ofHours(12);

    private final SecretKey key;

    // EPOLA_JWT_SECRET must be at least 32 characters and identical in user-service
    // and the gateway. The default is only for local development.
    public JwtService(@Value("${EPOLA_JWT_SECRET:epola-development-secret-key-do-not-use-in-production}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role", user.getRole().name())
                .claim("name", user.getFullName())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + VALID_FOR.toMillis()))
                .signWith(key)
                .compact();
    }
}