package com.fitness.api.controller;

import com.fitness.api.common.BizException;
import com.fitness.api.common.Result;
import com.fitness.api.entity.Order;
import com.fitness.api.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderRepository repo;

    public OrderController(OrderRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Result<List<Order>> list() {
        return Result.ok(repo.findAll());
    }

    @PostMapping
    public Result<Order> create(@RequestBody Order o) {
        if (o.getOrderNo() == null || o.getOrderNo().isBlank()) {
            o.setOrderNo("ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4));
        }
        if (o.getAmount() == null) {
            o.setAmount(BigDecimal.ZERO);
        }
        if (o.getStatus() == null || o.getStatus().isBlank()) {
            o.setStatus("PAID");
        }
        return Result.ok(repo.save(o));
    }

    @PutMapping("/{id}")
    public Result<Order> update(@PathVariable Long id, @RequestBody Order o) {
        if (!repo.existsById(id)) {
            throw new BizException(404, "订单不存在");
        }
        o.setId(id);
        return Result.ok(repo.save(o));
    }
}
