package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.Project;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.service.ProjectService;
import com.bamboohub.service.InventoryRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProjectBudgetServiceImpl {
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private InventoryRecordService inventoryRecordService;
    
    /**
     * 每小时更新一次项目的实际消耗量
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void updateProjectActualCosts() {
        System.out.println("开始更新项目实际消耗量: " + java.time.LocalDateTime.now());
        
        // 获取所有未删除的项目
        QueryWrapper<Project> projectQuery = new QueryWrapper<>();
        projectQuery.eq("is_deleted", 0);
        List<Project> projects = projectService.list(projectQuery);
        
        for (Project project : projects) {
            // 计算该项目的实际消耗量
            QueryWrapper<InventoryRecord> inventoryQuery = new QueryWrapper<>();
            inventoryQuery.eq("project_id", project.getId());
            // 只统计出库记录
            inventoryQuery.eq("type", "consume");
            inventoryQuery.eq("is_deleted", 0);
            
            BigDecimal totalConsumption = BigDecimal.ZERO;
            List<InventoryRecord> consumptionRecords = inventoryRecordService.list(inventoryQuery);
            for (InventoryRecord record : consumptionRecords) {
                totalConsumption = totalConsumption.add(record.getQuantity());
            }
            
            // 更新项目的实际消耗量
            project.setActualCost(totalConsumption);
            projectService.updateById(project);
        }
        
        System.out.println("项目实际消耗量更新完成，共更新 " + projects.size() + " 个项目");
    }
    
    /**
     * 手动更新指定项目实际消耗量
     */
    public void updateProjectActualCost(Long projectId) {
        Project project = projectService.getById(projectId);
        if (project != null) {
            // 计算该项目的实际消耗量
            QueryWrapper<InventoryRecord> inventoryQuery = new QueryWrapper<>();
            inventoryQuery.eq("project_id", projectId);
            // 只统计出库记录
            inventoryQuery.eq("type", "consume");
            inventoryQuery.eq("is_deleted", 0);
            
            BigDecimal totalConsumption = BigDecimal.ZERO;
            List<InventoryRecord> consumptionRecords = inventoryRecordService.list(inventoryQuery);
            for (InventoryRecord record : consumptionRecords) {
                totalConsumption = totalConsumption.add(record.getQuantity());
            }
            
            // 更新项目的实际消耗量
            project.setActualCost(totalConsumption);
            projectService.updateById(project);
        }
    }
}
