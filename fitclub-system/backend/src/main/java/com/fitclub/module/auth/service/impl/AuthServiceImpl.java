package com.fitclub.module.auth.service.impl;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.audit.service.OperationLogService;
import com.fitclub.module.auth.dto.LoginDTO;
import com.fitclub.module.auth.entity.SysUser;
import com.fitclub.module.auth.mapper.SysRoleMapper;
import com.fitclub.module.auth.mapper.SysUserMapper;
import com.fitclub.module.auth.service.AuthService;
import com.fitclub.module.auth.vo.LoginVO;
import com.fitclub.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/** 对应《系统实现及部署报告》代码 4-1：四类失败统一 401 AUTH_FAILED，防账号枚举 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final OperationLogService operationLogService;

    @Override
    public LoginVO login(LoginDTO dto) {
        long start = System.currentTimeMillis();
        SysUser user = userMapper.selectByUsername(dto.getUsername());
        String ip = clientIp();
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())
                || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            operationLogService.recordLogin(dto.getUsername(), null, false, ip,
                    (int) (System.currentTimeMillis() - start));
            throw new BusinessException(ErrorCode.AUTH_FAILED);
        }
        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getUserId());
        if (roles.isEmpty()) {
            operationLogService.recordLogin(dto.getUsername(), user.getUserId(), false, ip,
                    (int) (System.currentTimeMillis() - start));
            throw new BusinessException(ErrorCode.AUTH_FAILED);
        }
        String token = jwtUtil.createToken(user.getUserId(), user.getUsername(), roles);
        userMapper.updateLastLoginTime(user.getUserId(), LocalDateTime.now());
        operationLogService.recordLogin(user.getUsername(), user.getUserId(), true, ip,
                (int) (System.currentTimeMillis() - start));
        return new LoginVO(token, user.getUserId(), user.getUsername(), roles);
    }

    private String clientIp() {
        var attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return "-";
        String xff = attrs.getRequest().getHeader("X-Forwarded-For");
        return xff == null || xff.isBlank() ? attrs.getRequest().getRemoteAddr() : xff.split(",")[0].trim();
    }
}
