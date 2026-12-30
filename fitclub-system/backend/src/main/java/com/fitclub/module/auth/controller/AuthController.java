package com.fitclub.module.auth.controller;

import com.fitclub.common.Result;
import com.fitclub.module.auth.dto.LoginDTO;
import com.fitclub.module.auth.service.AuthService;
import com.fitclub.module.auth.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok(authService.login(dto));
    }
}
