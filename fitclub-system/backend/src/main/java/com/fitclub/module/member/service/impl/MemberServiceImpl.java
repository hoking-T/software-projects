package com.fitclub.module.member.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.PageResult;
import com.fitclub.module.auth.entity.SysUser;
import com.fitclub.module.auth.mapper.SysRoleMapper;
import com.fitclub.module.auth.mapper.SysUserMapper;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.mapper.CoachMapper;
import com.fitclub.module.member.dto.MemberDTO;
import com.fitclub.module.member.entity.Member;
import com.fitclub.module.member.mapper.MemberMapper;
import com.fitclub.module.member.service.MemberService;
import com.fitclub.module.member.vo.MemberVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    private final MemberMapper memberMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final CoachMapper coachMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberVO create(MemberDTO dto) {
        if (memberMapper.countByPhone(dto.getPhone(), null) > 0) {
            throw new BusinessException(ErrorCode.PHONE_EXISTS);
        }
        if (userMapper.existsByUsername(dto.getPhone()) > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getPhone());
        user.setPassword(passwordEncoder.encode(last6(dto.getPhone())));
        user.setRealName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        userMapper.insert(user);
        roleMapper.insertUserRole(user.getUserId(), roleMapper.selectIdByCode("MEMBER"));

        Member m = new Member();
        m.setUserId(user.getUserId());
        m.setMemberNo(nextMemberNo());
        m.setName(dto.getName());
        m.setGender(dto.getGender());
        m.setPhone(dto.getPhone());
        m.setBirthDate(dto.getBirthDate());
        m.setCoachId(dto.getCoachId());
        m.setJoinDate(LocalDate.now());
        m.setStatus("ACTIVE");
        m.setRemark(dto.getRemark());
        memberMapper.insert(m);
        return toVO(m);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MemberVO update(MemberDTO dto) {
        Member m = memberMapper.selectById(dto.getMemberId());
        if (m == null) throw new BusinessException(ErrorCode.MEMBER_DISABLED);
        if (memberMapper.countByPhone(dto.getPhone(), m.getMemberId()) > 0) {
            throw new BusinessException(ErrorCode.PHONE_EXISTS);
        }
        m.setName(dto.getName());
        m.setGender(dto.getGender());
        m.setPhone(dto.getPhone());
        m.setBirthDate(dto.getBirthDate());
        m.setCoachId(dto.getCoachId());
        m.setRemark(dto.getRemark());
        memberMapper.updateById(m);
        return toVO(m);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disable(Long memberId) {
        Member m = memberMapper.selectById(memberId);
        if (m == null) throw new BusinessException(ErrorCode.MEMBER_DISABLED);
        m.setStatus("DISABLED");
        memberMapper.updateById(m);
        SysUser user = userMapper.selectById(m.getUserId());
        if (user != null) {
            user.setStatus(0);
            userMapper.updateById(user);
        }
    }

    @Override
    public PageResult<MemberVO> page(String keyword, String status, Long coachId, long page, long size) {
        IPage<Member> p = memberMapper.selectPageWithKeyword(new Page<>(page, size), keyword, status, coachId);
        return PageResult.of(p, this::toVO);
    }

    @Override
    public MemberVO getById(Long memberId) {
        Member m = memberMapper.selectById(memberId);
        if (m == null) throw new BusinessException(ErrorCode.MEMBER_DISABLED);
        return toVO(m);
    }

    private MemberVO toVO(Member m) {
        String coachName = null;
        if (m.getCoachId() != null) {
            Coach c = coachMapper.selectById(m.getCoachId());
            coachName = c == null ? null : c.getName();
        }
        return new MemberVO(m.getMemberId(), m.getMemberNo(), m.getName(), m.getGender(),
                MemberVO.maskPhone(m.getPhone()), m.getCoachId(), coachName, m.getJoinDate(), m.getStatus());
    }

    private String nextMemberNo() {
        return "M" + LocalDate.now().getYear() + String.format("%05d", System.currentTimeMillis() % 100000);
    }

    private String last6(String phone) {
        return phone.length() >= 6 ? phone.substring(phone.length() - 6) : phone;
    }
}
