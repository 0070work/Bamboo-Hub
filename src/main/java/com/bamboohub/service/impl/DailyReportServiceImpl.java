package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.dto.DailyReportDTO;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.Project;
import com.bamboohub.service.DailyReportService;
import com.bamboohub.service.MaterialApplicationService;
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
    private MaterialApplicationService materialApplicationService;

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

        // 统计入库和出库 - 使用新的类型值
        QueryWrapper<InventoryRecord> inboundQuery = new QueryWrapper<>();
        inboundQuery.in("type", "purchase", "return_in")
                  .ge("create_time", startOfDay)
                  .le("create_time", endOfDay)
                  .eq("is_deleted", 0);

        QueryWrapper<InventoryRecord> outboundQuery = new QueryWrapper<>();
        outboundQuery.in("type", "consume", "scrap")
                    .ge("create_time", startOfDay)
                    .le("create_time", endOfDay)
                    .eq("is_deleted", 0);

        List<InventoryRecord> inboundRecords = inventoryRecordService.list(inboundQuery);
        List<InventoryRecord> outboundRecords = inventoryRecordService.list(outboundQuery);

        // 计算入库总量（BigDecimal 求和）
        BigDecimal totalInbound = inboundRecords.stream()
            .map(InventoryRecord::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 计算出库总量（BigDecimal 求和）
        BigDecimal totalOutbound = outboundRecords.stream()
            .map(InventoryRecord::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        report.setTotalInbound(totalInbound.intValue());
        report.setTotalOutbound(totalOutbound.intValue());
        report.setTotalStockChange(totalInbound.intValue() - totalOutbound.intValue());

        // 计算成本
        BigDecimal inboundCost = inboundRecords.stream()
            .map(record -> {
                BigDecimal unitPrice = record.getUnitPrice() != null ? record.getUnitPrice() : BigDecimal.ZERO;
                return unitPrice.multiply(record.getQuantity());
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outboundCost = outboundRecords.stream()
            .map(record -> {
                BigDecimal unitPrice = record.getUnitPrice() != null ? record.getUnitPrice() : BigDecimal.ZERO;
                return unitPrice.multiply(record.getQuantity());
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.setTotalInboundCost(inboundCost);
        report.setTotalOutboundCost(outboundCost);

        // 统计申请状态
        QueryWrapper<MaterialApplication> applicationQuery = new QueryWrapper<>();
        applicationQuery.ge("create_time", startOfDay)
                      .le("create_time", endOfDay)
                      .eq("is_deleted", 0);

        List<MaterialApplication> applications = materialApplicationService.list(applicationQuery);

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
                    materialUsage.getOrDefault(materialName, 0) + record.getQuantity().intValue());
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
                        projectUsage.getOrDefault(projectName, 0) + record.getQuantity().intValue());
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

    @Override
    public DailyReportDTO generateWeeklyReport(LocalDate startDate, LocalDate endDate) {
        DailyReportDTO weeklyReport = new DailyReportDTO();
        weeklyReport.setDate(startDate); // 使用开始日期作为报告日期

        // 设置时间范围
        LocalDateTime startOfWeek = startDate.atStartOfDay();
        LocalDateTime endOfWeek = endDate.atTime(LocalTime.MAX);

        // 统计入库和出库 - 使用新的类型值
        QueryWrapper<InventoryRecord> inboundQuery = new QueryWrapper<>();
        inboundQuery.in("type", "purchase", "return_in")
                  .ge("create_time", startOfWeek)
                  .le("create_time", endOfWeek)
                  .eq("is_deleted", 0);

        QueryWrapper<InventoryRecord> outboundQuery = new QueryWrapper<>();
        outboundQuery.in("type", "consume", "scrap")
                    .ge("create_time", startOfWeek)
                    .le("create_time", endOfWeek)
                    .eq("is_deleted", 0);

        List<InventoryRecord> inboundRecords = inventoryRecordService.list(inboundQuery);
        List<InventoryRecord> outboundRecords = inventoryRecordService.list(outboundQuery);

        // 计算入库总量（BigDecimal 求和）
        BigDecimal totalInbound = inboundRecords.stream()
            .map(InventoryRecord::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 计算出库总量（BigDecimal 求和）
        BigDecimal totalOutbound = outboundRecords.stream()
            .map(InventoryRecord::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        weeklyReport.setTotalInbound(totalInbound.intValue());
        weeklyReport.setTotalOutbound(totalOutbound.intValue());
        weeklyReport.setTotalStockChange(totalInbound.intValue() - totalOutbound.intValue());

        // 计算成本
        BigDecimal inboundCost = inboundRecords.stream()
            .map(record -> {
                BigDecimal unitPrice = record.getUnitPrice() != null ? record.getUnitPrice() : BigDecimal.ZERO;
                return unitPrice.multiply(record.getQuantity());
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outboundCost = outboundRecords.stream()
            .map(record -> {
                BigDecimal unitPrice = record.getUnitPrice() != null ? record.getUnitPrice() : BigDecimal.ZERO;
                return unitPrice.multiply(record.getQuantity());
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        weeklyReport.setTotalInboundCost(inboundCost);
        weeklyReport.setTotalOutboundCost(outboundCost);

        // 统计申请状态（获取周期内的所有申请）
        QueryWrapper<MaterialApplication> applicationQuery = new QueryWrapper<>();
        applicationQuery.ge("create_time", startOfWeek)
                      .le("create_time", endOfWeek)
                      .eq("is_deleted", 0);

        List<MaterialApplication> applications = materialApplicationService.list(applicationQuery);

        weeklyReport.setPendingApplications(Math.toIntExact(applications.stream()
            .filter(app -> "pending".equals(app.getStatus())).count()));
        weeklyReport.setApprovedApplications(Math.toIntExact(applications.stream()
            .filter(app -> "approved".equals(app.getStatus())).count()));
        weeklyReport.setRejectedApplications(Math.toIntExact(applications.stream()
            .filter(app -> "rejected".equals(app.getStatus())).count()));

        // 统计活跃项目（周期内正在进行的项目）
        QueryWrapper<Project> projectQuery = new QueryWrapper<>();
        projectQuery.eq("is_deleted", 0)
                   .and(wrapper -> wrapper
                       .le("start_date", endDate)
                       .and(w -> w
                           .ge("end_date", startDate)
                           .or()
                           .isNull("end_date")
                       ));
        weeklyReport.setActiveProjects(Math.toIntExact(projectService.count(projectQuery)));

        // 统计周期内新增项目
        QueryWrapper<Project> newProjectQuery = new QueryWrapper<>();
        newProjectQuery.ge("create_time", startOfWeek)
                      .le("create_time", endOfWeek)
                      .eq("is_deleted", 0);
        weeklyReport.setNewProjectsToday(Math.toIntExact(projectService.count(newProjectQuery)));

        // 统计材料使用量
        Map<String, Integer> materialUsage = new HashMap<>();
        for (InventoryRecord record : outboundRecords) {
            Material material = materialService.getById(record.getMaterialId());
            if (material != null) {
                String materialName = material.getName();
                materialUsage.put(materialName,
                    materialUsage.getOrDefault(materialName, 0) + record.getQuantity().intValue());
            }
        }
        weeklyReport.setMaterialUsage(materialUsage);

        // 统计项目使用量
        Map<String, Integer> projectUsage = new HashMap<>();
        for (InventoryRecord record : outboundRecords) {
            if (record.getProjectId() != null) {
                Project project = projectService.getById(record.getProjectId());
                if (project != null) {
                    String projectName = project.getName();
                    projectUsage.put(projectName,
                        projectUsage.getOrDefault(projectName, 0) + record.getQuantity().intValue());
                }
            }
        }
        weeklyReport.setProjectUsage(projectUsage);

        // 计算总消耗量
        weeklyReport.setTotalConsumption(outboundCost);

        return weeklyReport;
    }
}
