package com.fitclub.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** 认证 + 角色路径拦截：/api/admin/** ADMIN、/api/coach/** COACH、/api/member/** MEMBER */
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        try {
            if (isPublic(path)) {
                chain.doFilter(request, response);
                return;
            }
            String header = request.getHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                writeError(response, ErrorCode.UNAUTHORIZED);
                return;
            }
            LoginUser user = jwtUtil.toLoginUser(header.substring(7));
            String required = requiredRole(path);
            if (required != null && !user.hasRole(required)) {
                writeError(response, ErrorCode.FORBIDDEN);
                return;
            }
            UserContext.set(user);
            chain.doFilter(request, response);
        } catch (Exception e) {
            writeError(response, ErrorCode.UNAUTHORIZED);
        } finally {
            UserContext.clear();
        }
    }

    private boolean isPublic(String path) {
        return path.equals("/api/auth/login")
                || path.equals("/actuator/health")
                || path.equals("/error")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/swagger-resources");
    }

    private String requiredRole(String path) {
        if (path.startsWith("/api/admin/")) return "ADMIN";
        if (path.startsWith("/api/coach/")) return "COACH";
        if (path.startsWith("/api/member/")) return "MEMBER";
        return null;
    }

    private void writeError(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setStatus(code.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code)));
    }
}
