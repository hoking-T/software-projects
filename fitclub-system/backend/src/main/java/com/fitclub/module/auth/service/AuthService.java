package com.fitclub.module.auth.service;

import com.fitclub.module.auth.dto.LoginDTO;
import com.fitclub.module.auth.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginDTO dto);
}
