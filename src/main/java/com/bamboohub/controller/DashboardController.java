package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.*;
import com.bamboohub.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private SupplierService supplierService;
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private InventoryRecordService inventoryRecordService;
    
    @Autowired
    private InventoryPredictionService inventoryPredictionService;
    
    /**
     * 获取管理员仪表盘统计数据
     */
    @GetMapping("/admin-stats")
    public Map<String, Object> getAdminStats() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 用户总数
            long totalUsers = userService.count();
            
            // 供应商数量
            long totalSuppliers = supplierService.count();
            
            // 材料种类数量
            long totalMaterials = materialService.count();
            
            // 项目总数
            long totalProjects = projectService.count();
            
            // 进行中项目数量
            QueryWrapper<Project> activeProjectQuery = new QueryWrapper<>();
            activeProjectQuery.eq("status", "进行中");
            activeProjectQuery.eq("is_deleted", 0);
            long activeProjects = projectService.count(activeProjectQuery);
            
            // 申请总数
            QueryWrapper<Application> applicationQuery = new QueryWrapper<>();
            applicationQuery.eq("is_deleted", 0);
            long totalApplications = applicationService.count(applicationQuery);
            
            // 待处理申请数量
            QueryWrapper<Application> pendingApplicationQuery = new QueryWrapper<>();
            pendingApplicationQuery.eq("status", "待审批");
            pendingApplicationQuery.eq("is_deleted", 0);
            long pendingApplications = applicationService.count(pendingApplicationQuery);
            
            // 已过期的材料数量
            QueryWrapper<Material> expiredMaterialQuery = new QueryWrapper<>();
            expiredMaterialQuery.lt("expiry_date", java.time.LocalDate.now());
            expiredMaterialQuery.eq("is_deleted", 0);
            long expiredMaterials = materialService.count(expiredMaterialQuery);
            
            // 库存总量 - 统计所有材料的 stock_quantity 总和
            QueryWrapper<Material> materialQuery = new QueryWrapper<>();
            materialQuery.eq("is_deleted", 0);
            long totalInventory = materialService.list(materialQuery)
                .stream()
                .mapToLong(Material::getStockQuantity)
                .sum();
            
            // 构造返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("totalUsers", totalUsers);
            data.put("totalSuppliers", totalSuppliers);
            data.put("totalMaterials", totalMaterials);
            data.put("totalProjects", totalProjects);
            data.put("activeProjects", activeProjects);
            data.put("totalApplications", totalApplications);
            data.put("pendingApplications", pendingApplications);
            data.put("expiredMaterials", expiredMaterials);
            data.put("totalInventory", totalInventory);
            
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", data);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "获取统计数据失败: " + e.getMessage());
        }
        
        return response;
    }
    
    /**
     * 获取材料库存统计数据
     */
    @GetMapping("/material-inventory-stats")
    public Map<String, Object> getMaterialInventoryStats() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取所有库存记录，按日期分组统计
            List<InventoryRecord> inventoryRecords = inventoryRecordService.list(
                new QueryWrapper<InventoryRecord>()
                    .eq("is_deleted", 0)
                    .orderByAsc("create_time")
            );
            
            // 按日期分组统计库存变化
            Map<String, Integer> dailyChanges = new HashMap<>();
            for (InventoryRecord record : inventoryRecords) {
                // 格式化日期为 MM-dd 格式
                String dateStr = record.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("MM-dd"));
                int quantity = record.getQuantity();
                // 入库增加库存，出库减少库存
                int change = "入库".equals(record.getType()) ? quantity : -quantity;
                dailyChanges.put(dateStr, dailyChanges.getOrDefault(dateStr, 0) + change);
            }
            
            // 计算累计库存数量
            Map<String, Integer> cumulativeData = new HashMap<>();
            int runningTotal = 0;
            
            // 按日期排序
            java.util.SortedMap<String, Integer> sortedChanges = new java.util.TreeMap<>(dailyChanges);
            
            for (Map.Entry<String, Integer> entry : sortedChanges.entrySet()) {
                runningTotal += entry.getValue();
                // 确保库存不为负数
                cumulativeData.put(entry.getKey(), Math.max(0, runningTotal));
            }
            

            
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", cumulativeData);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("msg", "获取库存统计数据失败: " + e.getMessage());
        }
        
        return response;
    }
    
    /**
     * 获取库存预警信息
     */
    @GetMapping("/inventory-warnings")
    public Map<String, Object> getInventoryWarnings() {
        return inventoryPredictionService.getAllInventoryWarnings();
    }
    
    /**
     * 预测特定材料的库存
     */
    @GetMapping("/predict-inventory/{materialId}")
    public Map<String, Object> predictInventory(@PathVariable Long materialId) {
        return inventoryPredictionService.predictInventory(materialId, 7);
    }
}



