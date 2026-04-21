package com.bamboohub.controller;

import com.bamboohub.dto.DailyReportDTO;
import com.bamboohub.service.DailyReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 日报控制器
 * 提供每日报告生成、周报统计等功能的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/daily-report")
public class DailyReportController {

    @Autowired
    private DailyReportService dailyReportService;

    @GetMapping("/daily")
    public Map<String, Object> getDailyReport(@RequestParam(required = false) String date) {
        LocalDate reportDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        
        DailyReportDTO report = dailyReportService.generateDailyReport(reportDate);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", report);
        
        return response;
    }

    @GetMapping("/weekly")
    public Map<String, Object> getWeeklyReport(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        DailyReportDTO report = dailyReportService.generateWeeklyReport(start, end);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", report);

        return response;
    }

    @GetMapping("/range")
    public Map<String, Object> getDailyReportRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        List<DailyReportDTO> reports = dailyReportService.generateDailyReportRange(start, end);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", reports);
        response.put("count", reports.size());

        return response;
    }
}
