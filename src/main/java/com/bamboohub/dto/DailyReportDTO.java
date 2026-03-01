package com.bamboohub.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class DailyReportDTO {
    private LocalDate date;
    
    // 库存相关统计
    /**
     * 入库数量
     */
    private Integer totalInbound;
    
    /**
     * 出库数量
     */
    private Integer totalOutbound;
    
    /**
     * 总库存变化
     */
    private Integer totalStockChange;
    
    // 申请相关统计
    /**
     * 待审批申请数
     */
    private Integer pendingApplications;
    
    /**
     * 已批准申请数
     */
    private Integer approvedApplications;
    
    /**
     * 已拒绝申请数
     */
    private Integer rejectedApplications;
    
    // 项目相关统计
    /**
     * 活跃项目数
     */
    private Integer activeProjects;
    
    /**
     * 今日新增项目数
     */
    private Integer newProjectsToday;
    
    // 耗材相关统计
    /**
     * 总消耗量
     */
    private BigDecimal totalConsumption;
    
    /**
     * 各材料使用量
     */
    private Map<String, Integer> materialUsage;
    
    /**
     * 各项目使用量
     */
    private Map<String, Integer> projectUsage;
    
    // 财务相关统计
    /**
     * 入库总成本
     */
    private BigDecimal totalInboundCost;
    
    /**
     * 出库总成本
     */
    private BigDecimal totalOutboundCost;
}



