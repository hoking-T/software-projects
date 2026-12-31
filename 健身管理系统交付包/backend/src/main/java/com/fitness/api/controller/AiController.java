package com.fitness.api.controller;

import com.fitness.api.common.Result;
import com.fitness.api.service.DeepSeekService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AiController {

    private final DeepSeekService deepSeekService;

    public AiController(DeepSeekService deepSeekService) {
        this.deepSeekService = deepSeekService;
    }

    @PostMapping("/ai/recommend")
    public Result<Map<String, Object>> recommend(@RequestBody Map<String, String> body) {
        String goal = body.getOrDefault("goal", "健康管理");
        String pref = body.getOrDefault("pref", "综合训练");
        String level = body.getOrDefault("level", "初学者");
        String days = body.getOrDefault("days", "3 天");

        // 优先调用 DeepSeek 生成个性化推荐；未配置 Key 或调用失败时降级到规则推荐
        if (deepSeekService.enabled()) {
            try {
                String systemPrompt = "你是健身俱乐部的资深私人顾问。根据会员的健身目标、训练经验、每周可训练天数和偏好项目，给出训练方向、推荐课程和建议教练，"
                        + "用中文，条理清晰、分点列出，控制在 180 字以内，不要使用 Markdown 标题。";
                String userPrompt = "会员情况：目标=" + goal + "；训练经验=" + level + "；每周可训练=" + days + "；偏好=" + pref;
                String content = deepSeekService.chat(systemPrompt, userPrompt);

                Map<String, Object> data = new LinkedHashMap<>();
                data.put("mode", "DEEPSEEK");
                data.put("goal", goal);
                data.put("level", level);
                data.put("pref", pref);
                data.put("days", days);
                data.put("message", content);
                return Result.ok(data);
            } catch (Exception e) {
                return Result.ok(fallback(goal, level, pref, days, "模型调用失败，已回退规则推荐：" + e.getMessage()));
            }
        }
        return Result.ok(fallback(goal, level, pref, days, "未配置 DeepSeek Key，当前为规则推荐演示。"));
    }

    private Map<String, Object> fallback(String goal, String level, String pref, String days, String message) {
        String project = pref.contains("瑜伽") ? "瑜伽舒展" : pref.contains("力量") ? "力量塑形" : "燃脂单车";
        String coach = pref.contains("瑜伽") ? "王教练" : pref.contains("力量") ? "李教练" : "赵教练";
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("mode", "RULE_FALLBACK");
        data.put("goal", goal);
        data.put("level", level);
        data.put("pref", pref);
        data.put("days", days);
        data.put("project", project);
        data.put("coach", coach);
        data.put("message", message);
        return data;
    }
}
