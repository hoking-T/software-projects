package com.fitness.api.service;

import com.fitness.api.common.BizException;
import com.fitness.api.dto.LoginRequest;
import com.fitness.api.dto.LoginResponse;
import com.fitness.api.entity.SysUser;
import com.fitness.api.repository.SysUserRepository;
import com.fitness.api.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final SysUserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(SysUserRepository userRepo, PasswordEncoder encoder, JwtService jwtService) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest req) {
        SysUser user = userRepo.findByUsername(req.getUsername())
                .orElseThrow(() -> new BizException(401, "账号或密码错误"));
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BizException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtService.generate(user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getUsername(), user.getRealName(), user.getRole());
    }
}
