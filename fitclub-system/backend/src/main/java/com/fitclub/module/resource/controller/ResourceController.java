package com.fitclub.module.resource.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.Result;
import com.fitclub.module.resource.entity.Equipment;
import com.fitclub.module.resource.entity.FitnessItem;
import com.fitclub.module.resource.entity.Venue;
import com.fitclub.module.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ResourceController {
    private final ResourceService resourceService;

    @GetMapping("/venues") public Result<IPage<Venue>> venues(@RequestParam(defaultValue="1") long page, @RequestParam(defaultValue="20") long size) { return Result.ok(resourceService.venues(page, size)); }
    @PostMapping("/venues") public Result<Venue> saveVenue(@RequestBody Venue v) { return Result.ok(resourceService.saveVenue(v)); }
    @DeleteMapping("/venues/{id}") public Result<Void> deleteVenue(@PathVariable Long id) { resourceService.deleteVenue(id); return Result.ok(); }

    @GetMapping("/items") public Result<IPage<FitnessItem>> items(@RequestParam(defaultValue="1") long page, @RequestParam(defaultValue="20") long size) { return Result.ok(resourceService.items(page, size)); }
    @PostMapping("/items") public Result<FitnessItem> saveItem(@RequestBody FitnessItem i) { return Result.ok(resourceService.saveItem(i)); }
    @DeleteMapping("/items/{id}") public Result<Void> deleteItem(@PathVariable Long id) { resourceService.deleteItem(id); return Result.ok(); }

    @GetMapping("/equipments") public Result<IPage<Equipment>> equipments(@RequestParam(defaultValue="1") long page, @RequestParam(defaultValue="20") long size) { return Result.ok(resourceService.equipments(page, size)); }
    @PostMapping("/equipments") public Result<Equipment> saveEquipment(@RequestBody Equipment e) { return Result.ok(resourceService.saveEquipment(e)); }
    @DeleteMapping("/equipments/{id}") public Result<Void> deleteEquipment(@PathVariable Long id) { resourceService.deleteEquipment(id); return Result.ok(); }
}
