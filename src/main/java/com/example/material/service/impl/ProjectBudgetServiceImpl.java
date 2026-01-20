package com.example.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.material.entity.Project;
import com.example.material.entity.InventoryRecord;
import com.example.material.service.ProjectService;
import com.example.material.service.InventoryRecordService;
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
        projectQuery.eq("deleted", 0);
        List<Project> projects = projectService.list(projectQuery);
        
        for (Project project : projects) {
            // 计算该项目的实际消耗量
            QueryWrapper<InventoryRecord> inventoryQuery = new QueryWrapper<>();
            inventoryQuery.eq("project_id", project.getId());
            inventoryQuery.eq("type", "out"); // 只统计出库记录
            inventoryQuery.eq("deleted", 0);
            
            int totalConsumption = 0;
            List<InventoryRecord> consumptionRecords = inventoryRecordService.list(inventoryQuery);
            for (InventoryRecord record : consumptionRecords) {
                totalConsumption += record.getQuantity();
            }
            
            // 更新项目的实际消耗量
            project.setActualCost(new BigDecimal(totalConsumption));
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
            inventoryQuery.eq("type", "out"); // 只统计出库记录
            inventoryQuery.eq("deleted", 0);
            
            int totalConsumption = 0;
            List<InventoryRecord> consumptionRecords = inventoryRecordService.list(inventoryQuery);
            for (InventoryRecord record : consumptionRecords) {
                totalConsumption += record.getQuantity();
            }
            
            // 更新项目的实际消耗量
            project.setActualCost(new BigDecimal(totalConsumption));
            projectService.updateById(project);
        }
    }
}