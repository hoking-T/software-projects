package com.fitness.api.controller;

import com.fitness.api.common.BizException;
import com.fitness.api.common.Result;
import com.fitness.api.entity.Booking;
import com.fitness.api.repository.BookingRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository repo;

    public BookingController(BookingRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Result<List<Booking>> list() {
        return Result.ok(repo.findAll());
    }

    @PostMapping
    public Result<Booking> create(@RequestBody Booking b) {
        if (b.getStatus() == null || b.getStatus().isBlank()) {
            b.setStatus("BOOKED");
        }
        return Result.ok(repo.save(b));
    }

    @PutMapping("/{id}")
    public Result<Booking> update(@PathVariable Long id, @RequestBody Booking b) {
        if (!repo.existsById(id)) {
            throw new BizException(404, "预约不存在");
        }
        b.setId(id);
        return Result.ok(repo.save(b));
    }

    @DeleteMapping("/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        repo.deleteById(id);
        return Result.ok();
    }
}
