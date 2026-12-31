package com.fitness.api.controller;

import com.fitness.api.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class GateController {

    @PostMapping("/gate/events")
    public Result<Map<String, Object>> gate(@RequestBody Map<String, String> body) {
        String uid = body.getOrDefault("cardUid", "");
        String direction = body.getOrDefault("direction", "ENTRY");
        boolean allowed = !uid.isBlank() && !"ID-EXPIRED-0000".equals(uid);
        return Result.ok(Map.of(
                "allowed", allowed,
                "direction", direction,
                "reason", allowed ? "DEMO_ALLOWED" : "CARD_INVALID",
                "message", allowed ? "演示鉴权通过" : "卡片无效或未绑定"));
    }
}
