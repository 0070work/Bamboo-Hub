package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.service.InventoryRecordService;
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
    private InventoryRecordService inventoryRecordService;
    
    /**
     * 每天凌晨 1 点执行过期预警检查
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkExpiryWarnings() {
        System.out.println("开始检查材料过期预警：" + LocalDate.now());
        
        // 从 inventory_record 表查询 7 天内即将过期的入库记录
        List<InventoryRecord> expiringRecords = getExpiringRecords(7);
        
        if (!expiringRecords.isEmpty()) {
            System.out.println("发现 " + expiringRecords.size() + " 个批次的材料即将过期:");
            for (InventoryRecord record : expiringRecords) {
                long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate());
                Material material = materialService.getById(record.getMaterialId());
                String materialName = material != null ? material.getName() : "未知材料";
                String batchNumber = record.getBatchNumber() != null ? record.getBatchNumber() : "无批次号";
                System.out.println("- " + materialName + " (批次：" + batchNumber + ") 还有 " + daysToExpiry + " 天过期");
                
                // 这里可以添加发送通知的逻辑，比如邮件、短信或系统内消息
                // sendExpiryNotification(material, record, (int) daysToExpiry);
            }
        } else {
            System.out.println("没有即将过期的材料");
        }
    }
    
    /**
     * 获取即将过期的入库记录
     * @param days 预警天数
     * @return 即将过期的入库记录列表
     */
    private List<InventoryRecord> getExpiringRecords(int days) {
        QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.gt("expiry_date", LocalDate.now());
        queryWrapper.le("expiry_date", LocalDate.now().plusDays(days));
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.in("type", "purchase", "return_in");
        queryWrapper.gt("quantity", 0);
        queryWrapper.orderByAsc("expiry_date");
        
        return inventoryRecordService.list(queryWrapper);
    }
    
    /**
     * 获取即将过期的材料列表
     */
    public Map<String, Object> getExpiringMaterials(int days) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 从 inventory_record 表查询即将过期的入库记录
            QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.gt("expiry_date", LocalDate.now());
            queryWrapper.le("expiry_date", LocalDate.now().plusDays(days));
            queryWrapper.eq("is_deleted", 0);
            queryWrapper.in("type", "purchase", "return_in");
            queryWrapper.gt("quantity", 0);
            queryWrapper.orderByAsc("expiry_date");
            
            List<InventoryRecord> expiringRecords = inventoryRecordService.list(queryWrapper);
            
            // 转换为带材料信息的 Map 列表
            List<Map<String, Object>> expiringData = expiringRecords.stream().map(record -> {
                Map<String, Object> recordData = new HashMap<>();
                recordData.put("record", record);
                Material material = materialService.getById(record.getMaterialId());
                recordData.put("material", material);
                recordData.put("daysToExpiry", java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate()));
                return recordData;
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
            // 从 inventory_record 表查询已过期的入库记录
            QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.lt("expiry_date", LocalDate.now());
            queryWrapper.eq("is_deleted", 0);
            queryWrapper.in("type", "purchase", "return_in");
            queryWrapper.gt("quantity", 0);
            queryWrapper.orderByDesc("expiry_date");
            
            List<InventoryRecord> expiredRecords = inventoryRecordService.list(queryWrapper);
            
            // 转换为带材料信息的 Map 列表
            List<Map<String, Object>> expiredData = expiredRecords.stream().map(record -> {
                Map<String, Object> recordData = new HashMap<>();
                recordData.put("record", record);
                Material material = materialService.getById(record.getMaterialId());
                recordData.put("material", material);
                recordData.put("daysExpired", Math.abs(java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate())));
                return recordData;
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
