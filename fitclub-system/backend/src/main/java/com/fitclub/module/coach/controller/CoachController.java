package com.fitclub.module.coach.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.Result;
import com.fitclub.module.coach.dto.CoachDTO;
import com.fitclub.module.coach.entity.Coach;
import com.fitclub.module.coach.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coaches")
@RequiredArgsConstructor
public class CoachController {
    private final CoachService coachService;

    @GetMapping
    public Result<IPage<Coach>> page(@RequestParam(defaultValue = "1") long page,
                                     @RequestParam(defaultValue = "10") long size,
                                     @RequestParam(required = false) String keyword) {
        return Result.ok(coachService.page(page, size, keyword));
    }

    @PostMapping
    public Result<Coach> create(@Valid @RequestBody CoachDTO dto) {
        return Result.ok(coachService.create(dto));
    }

    @PutMapping
    public Result<Coach> update(@Valid @RequestBody CoachDTO dto) {
        return Result.ok(coachService.update(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        coachService.disable(id);
        return Result.ok();
    }
}
