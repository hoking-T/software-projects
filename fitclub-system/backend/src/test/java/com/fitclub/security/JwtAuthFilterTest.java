package com.fitclub.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitclub.common.ErrorCode;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthFilterTest {
    private static final String SECRET = "fitclub-demo-secret-key-at-least-32-chars-long-2026";
    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 7200000L);
    private JwtAuthFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthFilter(jwtUtil,
                new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule()));
    }

    @AfterEach
    void tearDown() { UserContext.clear(); }

    @Test
    void publicPathPassesWithoutToken() throws Exception {
        var req = new MockHttpServletRequest("POST", "/api/auth/login");
        var resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, resp, chain);
        verify(chain).doFilter(req, resp);
        assertEquals(200, resp.getStatus());
    }

    @Test
    void actuatorHealthIsPublic() throws Exception {
        var req = new MockHttpServletRequest("GET", "/actuator/health");
        var resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, resp, chain);
        verify(chain).doFilter(req, resp);
    }

    @Test
    void missingTokenReturns401() throws Exception {
        var req = new MockHttpServletRequest("GET", "/api/admin/members");
        var resp = new MockHttpServletResponse();
        filter.doFilter(req, resp, mock(FilterChain.class));
        assertEquals(ErrorCode.UNAUTHORIZED.getStatus().value(), resp.getStatus());
        assertTrue(resp.getContentAsString().contains("UNAUTHORIZED"));
    }

    @Test
    void validAdminTokenPassesAdminPath() throws Exception {
        var req = new MockHttpServletRequest("GET", "/api/admin/members");
        req.addHeader("Authorization", "Bearer " + jwtUtil.createToken(1L, "admin", List.of("ADMIN")));
        var resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, resp, chain);
        verify(chain).doFilter(req, resp);
        assertEquals(200, resp.getStatus());
    }

    @Test
    void memberTokenForbiddenOnAdminPath() throws Exception {
        var req = new MockHttpServletRequest("GET", "/api/admin/members");
        req.addHeader("Authorization", "Bearer " + jwtUtil.createToken(10L, "member001", List.of("MEMBER")));
        var resp = new MockHttpServletResponse();
        filter.doFilter(req, resp, mock(FilterChain.class));
        assertEquals(ErrorCode.FORBIDDEN.getStatus().value(), resp.getStatus());
        assertTrue(resp.getContentAsString().contains("FORBIDDEN"));
    }

    @Test
    void invalidTokenReturns401() throws Exception {
        var req = new MockHttpServletRequest("GET", "/api/bookings");
        req.addHeader("Authorization", "Bearer invalid.token.value");
        var resp = new MockHttpServletResponse();
        filter.doFilter(req, resp, mock(FilterChain.class));
        assertEquals(ErrorCode.UNAUTHORIZED.getStatus().value(), resp.getStatus());
    }

    @Test
    void nonRolePathRequiresOnlyValidToken() throws Exception {
        var req = new MockHttpServletRequest("POST", "/api/bookings");
        req.addHeader("Authorization", "Bearer " + jwtUtil.createToken(10L, "member001", List.of("MEMBER")));
        var resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        filter.doFilter(req, resp, chain);
        verify(chain).doFilter(req, resp);
    }

    @Test
    void userContextClearedAfterChain() throws Exception {
        var req = new MockHttpServletRequest("GET", "/api/coach/workbench");
        req.addHeader("Authorization", "Bearer " + jwtUtil.createToken(2L, "coach001", List.of("COACH")));
        FilterChain chain = (r, s) -> assertNotNull(UserContext.get());
        filter.doFilter(req, new MockHttpServletResponse(), chain);
        assertNull(UserContext.get());
    }
}
