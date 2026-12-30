package com.fitclub.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expirationMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String createToken(Long userId, String username, List<String> roles) {
        Date now = new Date();
        return Jwts.builder()
                .claims()
                    .subject(username)
                    .add("userId", userId)
                    .add("roles", roles)
                    .issuedAt(now)
                    .expiration(new Date(now.getTime() + expirationMs))
                    .and()
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    @SuppressWarnings("unchecked")
    public LoginUser toLoginUser(String token) {
        Claims c = parse(token);
        return new LoginUser(
                ((Number) c.get("userId")).longValue(),
                c.getSubject(),
                (List<String>) c.get("roles")
        );
    }
}
