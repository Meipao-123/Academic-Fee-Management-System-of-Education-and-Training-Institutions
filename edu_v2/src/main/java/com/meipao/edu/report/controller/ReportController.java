package com.meipao.edu.report.controller;

import com.meipao.edu.core.model.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/report")
@RequiredArgsConstructor
public class ReportController {

    private final JdbcTemplate jdbc;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        String today = LocalDate.now().toString();
        BigDecimal revenue = jdbc.queryForObject(
                "SELECT COALESCE(SUM(amount),0) FROM t_enr_payment WHERE DATE(created_at)=? AND status='CONFIRMED'",
                BigDecimal.class, today);
        Integer newLeads = jdbc.queryForObject(
                "SELECT COUNT(*) FROM t_crm_lead WHERE DATE(created_at)=? AND deleted=false",
                Integer.class, today);
        Integer totalClasses = jdbc.queryForObject(
                "SELECT COUNT(*) FROM t_enr_class WHERE deleted=false", Integer.class);
        var occupancy = jdbc.queryForMap(
                "SELECT COALESCE(SUM(occupied_count),0) AS occ, COALESCE(SUM(max_capacity),1) AS cap FROM t_enr_class WHERE deleted=false");
        long occ = ((Number) occupancy.get("occ")).longValue();
        long cap = ((Number) occupancy.get("cap")).longValue();
        int occupancyPct = cap > 0 ? (int) (occ * 100 / cap) : 0;

        Map<String, Object> data = Map.of(
                "todayRevenue", revenue,
                "newLeads", newLeads,
                "totalClasses", totalClasses,
                "occupancyRate", occupancyPct
        );
        return ApiResponse.success(data);
    }

    @GetMapping("/funnels")
    public ApiResponse<String> funnels() { return ApiResponse.success("funnel_data"); }

    @GetMapping("/revenue")
    public ApiResponse<String> revenue() { return ApiResponse.success("revenue_data"); }
}
