package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.InventoryBatch;
import com.bamboohub.entity.Material;
import com.bamboohub.service.InventoryBatchService;
import com.bamboohub.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
public class ExpiryWarningServiceImpl {
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private InventoryBatchService inventoryBatchService;
    
    /**
     * 每天凌晨 1 点执行过期预警检查
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkExpiryWarnings() {
        System.out.println("开始检查材料过期预警：" + LocalDate.now());
        
        // 从 inventory_batch 表查询 7 天内即将过期的批次
        List<InventoryBatch> expiringBatches = inventoryBatchService.getExpiringSoonBatches();
        
        if (!expiringBatches.isEmpty()) {
            System.out.println("发现 " + expiringBatches.size() + " 个批次的材料即将过期:");
            for (InventoryBatch batch : expiringBatches) {
                long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), batch.getExpiryDate());
                Material material = materialService.getById(batch.getMaterialId());
                String materialName = material != null ? material.getName() : "未知材料";
                System.out.println("- " + materialName + " (批次：" + batch.getBatchNumber() + ") 还有 " + daysToExpiry + " 天过期");
                
                // 这里可以添加发送通知的逻辑，比如邮件、短信或系统内消息
                // sendExpiryNotification(material, batch, (int) daysToExpiry);
            }
        } else {
            System.out.println("没有即将过期的材料");
        }
    }
    
    /**
     * 获取即将过期的材料列表
     */
    public Map<String, Object> getExpiringMaterials(int days) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 从 inventory_batch 表查询即将过期的批次
            QueryWrapper<InventoryBatch> queryWrapper = new QueryWrapper<>();
            queryWrapper.gt("expiry_date", LocalDate.now());
            queryWrapper.le("expiry_date", LocalDate.now().plusDays(days));
            queryWrapper.eq("is_deleted", 0);
            queryWrapper.orderByAsc("expiry_date");
            
            List<InventoryBatch> expiringBatches = inventoryBatchService.list(queryWrapper);
            
            // 转换为带材料信息的 Map 列表
            List<Map<String, Object>> expiringData = expiringBatches.stream().map(batch -> {
                Map<String, Object> batchData = new HashMap<>();
                batchData.put("batch", batch);
                Material material = materialService.getById(batch.getMaterialId());
                batchData.put("material", material);
                batchData.put("daysToExpiry", java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), batch.getExpiryDate()));
                return batchData;
            }).collect(Collectors.toList());
            
            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", expiringData);
            result.put("count", expiringData.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取即将过期材料失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 获取已过期的材料列表
     */
    public Map<String, Object> getExpiredMaterials() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 从 inventory_batch 表查询已过期的批次
            List<InventoryBatch> expiredBatches = inventoryBatchService.getExpiredBatches();
            
            // 转换为带材料信息的 Map 列表
            List<Map<String, Object>> expiredData = expiredBatches.stream().map(batch -> {
                Map<String, Object> batchData = new HashMap<>();
                batchData.put("batch", batch);
                Material material = materialService.getById(batch.getMaterialId());
                batchData.put("material", material);
                batchData.put("daysExpired", Math.abs(java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), batch.getExpiryDate())));
                return batchData;
            }).collect(Collectors.toList());
            
            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", expiredData);
            result.put("count", expiredData.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取已过期材料失败：" + e.getMessage());
        }
        
        return result;
    }
}



