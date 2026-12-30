package com.fitclub.module.member.service;

import com.fitclub.common.PageResult;
import com.fitclub.module.member.dto.MemberDTO;
import com.fitclub.module.member.vo.MemberVO;

public interface MemberService {
    MemberVO create(MemberDTO dto);
    MemberVO update(MemberDTO dto);
    void disable(Long memberId);
    PageResult<MemberVO> page(String keyword, String status, Long coachId, long page, long size);
    MemberVO getById(Long memberId);
}
