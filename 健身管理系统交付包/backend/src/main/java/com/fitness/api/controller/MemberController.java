package com.fitness.api.controller;

import com.fitness.api.common.BizException;
import com.fitness.api.common.Result;
import com.fitness.api.entity.Member;
import com.fitness.api.repository.MemberRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberRepository repo;

    public MemberController(MemberRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Result<List<Member>> list() {
        return Result.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public Result<Member> get(@PathVariable Long id) {
        return Result.ok(repo.findById(id).orElseThrow(() -> new BizException(404, "会员不存在")));
    }

    @PostMapping
    public Result<Member> create(@RequestBody Member m) {
        if (m.getMemberNo() == null || m.getMemberNo().isBlank()) {
            m.setMemberNo("MB" + System.currentTimeMillis());
        }
        return Result.ok(repo.save(m));
    }

    @PutMapping("/{id}")
    public Result<Member> update(@PathVariable Long id, @RequestBody Member m) {
        if (!repo.existsById(id)) {
            throw new BizException(404, "会员不存在");
        }
        m.setId(id);
        return Result.ok(repo.save(m));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return Result.ok();
    }
}
