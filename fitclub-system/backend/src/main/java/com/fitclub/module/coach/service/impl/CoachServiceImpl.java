package com.fitclub.module.coach.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.auth.mapper.SysRoleMapper;
import com.fitclub.module.auth.mapper.SysUserMapper;
import com.fitclub.module.auth.entity.SysUser;
import com.fitclub.module.coach.dto.CoachDTO;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.coach.service.CoachService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** 对应《系统实现及部署报告》代码 4-2：账号 + 角色 + 档案同一事务 */
@Service
@RequiredArgsConstructor
public class CoachServiceImpl implements CoachService {
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final CoachMapper coachMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Coach create(CoachDTO dto) {
        String username = dto.getPhone();
        if (userMapper.existsByUsername(username) > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setRealName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(last6(username)));
        user.setStatus(1);
        userMapper.insert(user);
        roleMapper.insertUserRole(user.getUserId(), roleMapper.selectIdByCode("COACH"));

        Coach coach = new Coach();
        coach.setUserId(user.getUserId());
        coach.setCoachNo(nextCoachNo());
        coach.setName(dto.getName());
        coach.setGender(dto.getGender());
        coach.setPhone(dto.getPhone());
        coach.setSpecialty(dto.getSpecialty());
        coach.setBio(dto.getBio());
        coach.setHireDate(dto.getHireDate() == null ? LocalDate.now() : dto.getHireDate());
        coach.setStatus("ACTIVE");
        coachMapper.insert(coach);
        return coach;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Coach update(CoachDTO dto) {
        Coach c = coachMapper.selectById(dto.getCoachId());
        if (c == null) throw new BusinessException(ErrorCode.COACH_NOT_FOUND);
        c.setName(dto.getName());
        c.setGender(dto.getGender());
        c.setPhone(dto.getPhone());
        c.setSpecialty(dto.getSpecialty());
        c.setBio(dto.getBio());
        coachMapper.updateById(c);
        return c;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long coachId) {
        Coach c = coachMapper.selectById(coachId);
        if (c == null) throw new BusinessException(ErrorCode.COACH_NOT_FOUND);
        c.setStatus("INACTIVE");
        coachMapper.updateById(c);
        SysUser u = userMapper.selectById(c.getUserId());
        if (u != null) {
            u.setStatus(0);
            userMapper.updateById(u);
        }
    }

    @Override
    public IPage<Coach> page(long page, long size, String keyword) {
        var q = Wrappers.<Coach>lambdaQuery();
        if (keyword != null && !keyword.isBlank()) {
            q.like(Coach::getName, keyword).or().like(Coach::getSpecialty, keyword);
        }
        return coachMapper.selectPage(new Page<>(page, size), q.orderByDesc(Coach::getCoachId));
    }

    private String nextCoachNo() {
        return "C" + LocalDate.now().getYear() + String.format("%04d", System.currentTimeMillis() % 10000);
    }

    private String last6(String phone) {
        return phone.length() >= 6 ? phone.substring(phone.length() - 6) : phone;
    }
}
