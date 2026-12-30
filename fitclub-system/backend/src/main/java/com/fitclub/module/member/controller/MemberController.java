package com.fitclub.module.member.controller;

import com.fitclub.common.PageResult;
import com.fitclub.common.Result;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.member.dto.MemberDTO;
import com.fitclub.module.member.service.MemberService;
import com.fitclub.module.member.vo.MemberVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/members")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @GetMapping
    public Result<PageResult<MemberVO>> page(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false) Long coachId,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        return Result.ok(memberService.page(keyword, status, coachId, page, size));
    }

    @GetMapping("/{id}")
    public Result<MemberVO> get(@PathVariable Long id) {
        return Result.ok(memberService.getById(id));
    }

    @OperationLog(module = "会员管理", operation = "新增会员")
    @PostMapping
    public Result<MemberVO> create(@Valid @RequestBody MemberDTO dto) {
        return Result.ok(memberService.create(dto));
    }

    @OperationLog(module = "会员管理", operation = "修改会员")
    @PutMapping
    public Result<MemberVO> update(@Valid @RequestBody MemberDTO dto) {
        return Result.ok(memberService.update(dto));
    }

    @OperationLog(module = "会员管理", operation = "停用会员")
    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        memberService.disable(id);
        return Result.ok();
    }
}
