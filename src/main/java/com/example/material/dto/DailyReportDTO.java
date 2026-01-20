package com.example.material.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class DailyReportDTO {
    private LocalDate date;
    
    // 库存相关统计
    private Integer totalInbound;  // 入库数量
    private Integer totalOutbound; // 出库数量
    private Integer totalStockChange; // 总库存变化
    
    // 申请相关统计
    private Integer pendingApplications; // 待审批申请数
    private Integer approvedApplications; // 已批准申请数
    private Integer rejectedApplications; // 已拒绝申请数
    
    // 项目相关统计
    private Integer activeProjects; // 活跃项目数
    private Integer newProjectsToday; // 今日新增项目数
    
    // 耗材相关统计
    private BigDecimal totalConsumption; // 总消耗量
    private Map<String, Integer> materialUsage; // 各材料使用量
    private Map<String, Integer> projectUsage; // 各项目使用量
    
    // 财务相关统计
    private BigDecimal totalInboundCost; // 入库总成本
    private BigDecimal totalOutboundCost; // 出库总成本
}