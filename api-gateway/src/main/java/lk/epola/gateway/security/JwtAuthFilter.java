package lk.epola.gateway.security;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

/**
 * Runs for every request that matches a route. It checks the JWT, then tells the
 * service who is signed in through the X-User-Id, X-User-Role and X-User-Name headers.
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private static final String BEARER = "Bearer ";
    private static final String[] USER_HEADERS = {"X-User-Id", "X-User-Role", "X-User-Name"};

    private final SecretKey key;

    // Must be the same secret user-service signs the tokens with.
    public JwtAuthFilter(@Value("${epola.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public int getOrder() {
        return -1; // before the routing filters
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // A browser preflight carries no token. The CORS settings answer it.
        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            return chain.filter(exchange);
        }

        // Sign up and sign in are open, but still strip any user headers a client sent.
        if (isPublic(request.getMethod(), path)) {
            return chain.filter(withUser(exchange, null));
        }

        Claims claims = readToken(request);
        if (claims == null) {
            return unauthorized(exchange, path);
        }
        return chain.filter(withUser(exchange, claims));
    }

    private boolean isPublic(HttpMethod method, String path) {
        return HttpMethod.POST.equals(method)
                && ("/api/auth/register".equals(path) || "/api/auth/login".equals(path));
    }

    /** Returns the token's claims, or null if it is missing, forged, expired or incomplete. */
    private Claims readToken(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            return null;
        }
        try {
            Claims claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(header.substring(BEARER.length()).trim())
                    .getPayload();
            boolean complete = claims.getSubject() != null && claims.get("role", String.class) != null;
            return complete ? claims : null;
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Removes any X-User-* headers from the client, then sets them from the token. */
    private ServerWebExchange withUser(ServerWebExchange exchange, Claims claims) {
        ServerHttpRequest request = exchange.getRequest().mutate().headers(headers -> {
            for (String header : USER_HEADERS) {
                headers.remove(header);
            }
            if (claims != null) {
                String name = claims.get("name", String.class);
                headers.set("X-User-Id", claims.getSubject());
                headers.set("X-User-Role", claims.get("role", String.class));
                // URL-encoded so names with non-ASCII letters survive in a header.
                headers.set("X-User-Name", URLEncoder.encode(name == null ? "" : name, StandardCharsets.UTF_8));
            }
        }).build();
        return exchange.mutate().request(request).build();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String path) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // The same shape as the ApiError the services return.
        String json = "{\"timestamp\":\"" + LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS)
                + "\",\"status\":401,\"error\":\"UNAUTHORIZED\""
                + ",\"message\":\"Please sign in to continue\""
                + ",\"path\":\"" + escape(path) + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}