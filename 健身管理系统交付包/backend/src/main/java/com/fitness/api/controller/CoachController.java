package com.fitness.api.controller;

import com.fitness.api.common.BizException;
import com.fitness.api.common.Result;
import com.fitness.api.entity.Coach;
import com.fitness.api.repository.CoachRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coaches")
public class CoachController {
    private final CoachRepository repo;

    public CoachController(CoachRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Result<List<Coach>> list() {
        return Result.ok(repo.findAll());
    }

    @GetMapping("/{id}")
    public Result<Coach> get(@PathVariable Long id) {
        return Result.ok(repo.findById(id).orElseThrow(() -> new BizException(404, "教练不存在")));
    }

    @PostMapping
    public Result<Coach> create(@RequestBody Coach c) {
        if (c.getCoachNo() == null || c.getCoachNo().isBlank()) {
            c.setCoachNo("CO" + System.currentTimeMillis());
        }
        return Result.ok(repo.save(c));
    }

    @PutMapping("/{id}")
    public Result<Coach> update(@PathVariable Long id, @RequestBody Coach c) {
        if (!repo.existsById(id)) {
            throw new BizException(404, "教练不存在");
        }
        c.setId(id);
        return Result.ok(repo.save(c));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return Result.ok();
    }
}
