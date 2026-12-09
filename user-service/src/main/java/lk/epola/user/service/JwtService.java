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

    private final SecretKey key;
    private final Duration validFor;

    // epola.jwt.secret must be at least 32 characters and identical in user-service
    // and the api-gateway, otherwise the gateway rejects every token.
    public JwtService(@Value("${epola.jwt.secret}") String secret,
                      @Value("${epola.jwt.hours:12}") long hours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.validFor = Duration.ofHours(hours);
    }

    public String createToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("role", user.getRole().name())
                .claim("name", user.getFullName())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + validFor.toMillis()))
                .signWith(key)
                .compact();
    }
}