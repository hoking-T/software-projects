package com.fitness.api.service;

import com.fitness.api.repository.*;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    private final MemberRepository memberRepo;
    private final CoachRepository coachRepo;
    private final BookingRepository bookingRepo;
    private final OrderRepository orderRepo;
    private final CardTypeRepository cardRepo;

    public DashboardService(MemberRepository memberRepo, CoachRepository coachRepo,
                            BookingRepository bookingRepo, OrderRepository orderRepo,
                            CardTypeRepository cardRepo) {
        this.memberRepo = memberRepo;
        this.coachRepo = coachRepo;
        this.bookingRepo = bookingRepo;
        this.orderRepo = orderRepo;
        this.cardRepo = cardRepo;
    }

    /** 数据看板概览（统计字段为真实计数，趋势/排行字段为演示数据） */
    public Map<String, Object> overview() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("memberTotal", memberRepo.count());
        m.put("activeMembers", memberRepo.countByStatus("ACTIVE"));
        m.put("coachTotal", coachRepo.count());
        m.put("bookingTotal", bookingRepo.count());
        m.put("orderTotal", orderRepo.count());

        // 核心指标卡
        m.put("metrics", List.of(
                metric("会员总数", memberRepo.count(), "+12%", "up"),
                metric("今日出勤", 128, "+8%", "up"),
                metric("本月收入", "¥86,400", "+15%", "up"),
                metric("器械使用率", "72%", "+6%", "up")));

        // 出勤率趋势（近 12 周）
        m.put("attendanceTrend", List.of(62, 65, 72, 70, 58, 71, 75, 72, 68, 78, 82, 86));

        // 热门课程/器械排行
        m.put("rankings", List.of(
                rank("动感单车", 286), rank("跑步机", 245), rank("私教增肌", 198),
                rank("瑜伽课", 176), rank("史密斯架", 134)));

        // 收支趋势（近 6 个月）
        m.put("incomeTrend", List.of(24000, 28000, 26000, 32000, 38000, 42000));
        m.put("expenseTrend", List.of(14000, 15000, 15000, 17000, 19000, 20000));

        // 本月概览
        m.put("monthOverview", List.of(
                metric("新增会员", 36, "+20%", "up"),
                metric("会员卡销售", 28, "+12%", "up"),
                metric("私教课收入", "¥28,600", "+18%", "up"),
                metric("器械维护", 5, "-14%", "down")));
        return m;
    }

    private Map<String, Object> metric(String label, Object value, String trend, String dir) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("label", label);
        m.put("value", value);
        m.put("trend", trend);
        m.put("dir", dir);
        return m;
    }

    private Map<String, Object> rank(String name, int count) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", name);
        m.put("count", count);
        return m;
    }
}
