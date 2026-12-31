package com.fitness.api.controller;

import com.fitness.api.common.Result;
import com.fitness.api.dto.LoginRequest;
import com.fitness.api.dto.LoginResponse;
import com.fitness.api.entity.SysUser;
import com.fitness.api.repository.SysUserRepository;
import com.fitness.api.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final SysUserRepository userRepo;

    public AuthController(AuthService authService, SysUserRepository userRepo) {
        this.authService = authService;
        this.userRepo = userRepo;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me(Authentication auth) {
        SysUser u = userRepo.findByUsername(auth.getName())
                .orElseThrow(() -> new com.fitness.api.common.BizException(404, "用户不存在"));
        return Result.ok(Map.of(
                "username", u.getUsername(),
                "realName", u.getRealName(),
                "role", u.getRole()));
    }
}
