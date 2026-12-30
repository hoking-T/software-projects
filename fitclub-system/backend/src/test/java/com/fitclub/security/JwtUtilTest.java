package com.fitclub.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {
    private static final String SECRET = "fitclub-demo-secret-key-at-least-32-chars-long-2026";
    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 7200000L);

    @Test
    void createAndParseToken() {
        String token = jwtUtil.createToken(42L, "admin", List.of("ADMIN"));
        LoginUser user = jwtUtil.toLoginUser(token);
        assertEquals(42L, user.userId());
        assertEquals("admin", user.username());
        assertTrue(user.hasRole("ADMIN"));
        assertFalse(user.hasRole("MEMBER"));
    }

    @Test
    void tamperedTokenRejected() {
        String token = jwtUtil.createToken(1L, "member", List.of("MEMBER"));
        // 修改 JWT 头部字符，签名校验必然失败
        char c = token.charAt(10);
        String tampered = token.substring(0, 10) + (c == 'A' ? 'B' : 'A') + token.substring(11);
        assertThrows(JwtException.class, () -> jwtUtil.toLoginUser(tampered));
    }

    @Test
    void otherSecretTokenRejected() {
        String token = new JwtUtil(SECRET + "-other", 7200000L)
                .createToken(1L, "member", List.of("MEMBER"));
        assertThrows(JwtException.class, () -> jwtUtil.toLoginUser(token));
    }
}
