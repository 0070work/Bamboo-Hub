package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.dto.DailyReportDTO;
import com.bamboohub.entity.Application;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.Project;
import com.bamboohub.service.DailyReportService;
import com.bamboohub.service.ApplicationService;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.service.MaterialService;
import com.bamboohub.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DailyReportServiceImpl implements DailyReportService {

    @Autowired
    private InventoryRecordService inventoryRecordService;
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private MaterialService materialService;

    @Override
    public DailyReportDTO generateDailyReport(LocalDate date) {
        DailyReportDTO report = new DailyReportDTO();
        report.setDate(date);
        
        // 设置时间范围
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        // 统计入库和出库
        QueryWrapper<InventoryRecord> inboundQuery = new QueryWrapper<>();
        inboundQuery.eq("type", "in")
                  .ge("create_time", startOfDay)
                  .le("create_time", endOfDay)
                  .eq("is_deleted", 0);
        
        QueryWrapper<InventoryRecord> outboundQuery = new QueryWrapper<>();
        outboundQuery.eq("type", "out")
                    .ge("create_time", startOfDay)
                    .le("create_time", endOfDay)
                    .eq("is_deleted", 0);
        
        List<InventoryRecord> inboundRecords = inventoryRecordService.list(inboundQuery);
        List<InventoryRecord> outboundRecords = inventoryRecordService.list(outboundQuery);
        
        report.setTotalInbound(inboundRecords.stream()
            .mapToInt(InventoryRecord::getQuantity).sum());
        report.setTotalOutbound(outboundRecords.stream()
            .mapToInt(InventoryRecord::getQuantity).sum());
        report.setTotalStockChange(report.getTotalInbound() - report.getTotalOutbound());
        
        // 计算成本
        BigDecimal inboundCost = inboundRecords.stream()
            .map(record -> {
                BigDecimal unitPrice = record.getUnitPrice() != null ? record.getUnitPrice() : BigDecimal.ZERO;
                return unitPrice.multiply(new BigDecimal(record.getQuantity()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outboundCost = outboundRecords.stream()
            .map(record -> {
                BigDecimal unitPrice = record.getUnitPrice() != null ? record.getUnitPrice() : BigDecimal.ZERO;
                return unitPrice.multiply(new BigDecimal(record.getQuantity()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        report.setTotalInboundCost(inboundCost);
        report.setTotalOutboundCost(outboundCost);
        
        // 统计申请状态
        QueryWrapper<Application> applicationQuery = new QueryWrapper<>();
        applicationQuery.ge("create_time", startOfDay)
                      .le("create_time", endOfDay)
                      .eq("is_deleted", 0);
        
        List<Application> applications = applicationService.list(applicationQuery);
        
        report.setPendingApplications(Math.toIntExact(applications.stream()
            .filter(app -> "pending".equals(app.getStatus())).count()));
        report.setApprovedApplications(Math.toIntExact(applications.stream()
            .filter(app -> "approved".equals(app.getStatus())).count()));
        report.setRejectedApplications(Math.toIntExact(applications.stream()
            .filter(app -> "rejected".equals(app.getStatus())).count()));
        
        // 统计活跃项目
        QueryWrapper<Project> projectQuery = new QueryWrapper<>();
        projectQuery.eq("is_deleted", 0)
                   .and(wrapper -> wrapper
                       .ge("start_date", date)
                       .or()
                       .le("end_date", date));
        report.setActiveProjects(Math.toIntExact(projectService.count(projectQuery)));
        
        // 统计今日新增项目
        QueryWrapper<Project> newProjectQuery = new QueryWrapper<>();
        newProjectQuery.ge("create_time", startOfDay)
                      .le("create_time", endOfDay)
                      .eq("is_deleted", 0);
        report.setNewProjectsToday(Math.toIntExact(projectService.count(newProjectQuery)));
        
        // 统计材料使用量
        Map<String, Integer> materialUsage = new HashMap<>();
        for (InventoryRecord record : outboundRecords) {
            Material material = materialService.getById(record.getMaterialId());
            if (material != null) {
                String materialName = material.getName();
                materialUsage.put(materialName, 
                    materialUsage.getOrDefault(materialName, 0) + record.getQuantity());
            }
        }
        report.setMaterialUsage(materialUsage);
        
        // 统计项目使用量
        Map<String, Integer> projectUsage = new HashMap<>();
        for (InventoryRecord record : outboundRecords) {
            if (record.getProjectId() != null) {
                Project project = projectService.getById(record.getProjectId());
                if (project != null) {
                    String projectName = project.getName();
                    projectUsage.put(projectName,
                        projectUsage.getOrDefault(projectName, 0) + record.getQuantity());
                }
            }
        }
        report.setProjectUsage(projectUsage);
        
        // 计算总消耗量
        report.setTotalConsumption(outboundCost);
        
        return report;
    }

    @Override
    public List<DailyReportDTO> generateDailyReportRange(LocalDate startDate, LocalDate endDate) {
        return java.util.stream.Stream.iterate(startDate, date -> date.plusDays(1))
            .limit(java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1)
            .map(this::generateDailyReport)
            .collect(Collectors.toList());
    }
}



