package com.bamboohub.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class InventoryPredictionService {
    
    @Autowired
    private InventoryRecordService inventoryRecordService;
    
    @Autowired
    private MaterialService materialService;
    
    /**
     * 预测材料未来库存
     * @param materialId 材料ID
     * @param days 预测天数
     * @return 预测结果
     */
    public Map<String, Object> predictInventory(Long materialId, int days) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取材料信息
            Material material = materialService.getById(materialId);
            if (material == null) {
                result.put("code", 404);
                result.put("msg", "材料不存在");
                return result;
            }
            
            // 获取历史库存记录（过去90天）
            LocalDateTime startDate = LocalDateTime.now().minusDays(90);
            QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("material_id", materialId);
            queryWrapper.eq("is_deleted", 0);
            queryWrapper.ge("create_time", startDate);
            queryWrapper.orderByAsc("create_time");
            
            List<InventoryRecord> records = inventoryRecordService.list(queryWrapper);
            
            if (records.isEmpty()) {
                result.put("code", 200);
                result.put("msg", "success");
                result.put("prediction", "暂无足够数据进行预测");
                result.put("warning", false);
                return result;
            }
            
            // 计算每日库存变化
            Map<LocalDate, Integer> dailyChanges = calculateDailyChanges(records);
            
            // 计算平均每日消耗量
            double avgDailyConsumption = calculateAverageDailyConsumption(dailyChanges);
            
            // 获取当前库存
            int currentStock = getCurrentStock(materialId);
            
            // 预测未来库存
            List<Map<String, Object>> predictions = new ArrayList<>();
            int predictedStock = currentStock;
            LocalDate currentDate = LocalDate.now();
            
            for (int i = 1; i <= days; i++) {
                LocalDate futureDate = currentDate.plusDays(i);
                predictedStock -= (int) Math.round(avgDailyConsumption);
                
                Map<String, Object> prediction = new HashMap<>();
                prediction.put("date", futureDate.toString());
                prediction.put("predictedStock", predictedStock);
                predictions.add(prediction);
            }
            
            // 判断是否需要预警（当预测库存低于安全阈值时）
            // 安全阈值设为当前库存的20%
            boolean warning = predictedStock < (currentStock * 0.2);
            
            result.put("code", 200);
            result.put("msg", "success");
            result.put("materialName", material.getName());
            result.put("currentStock", currentStock);
            result.put("avgDailyConsumption", avgDailyConsumption);
            result.put("predictions", predictions);
            result.put("warning", warning);
            
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "预测失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 计算每日库存变化
     */
    private Map<LocalDate, Integer> calculateDailyChanges(List<InventoryRecord> records) {
        Map<LocalDate, Integer> dailyChanges = new HashMap<>();
        
        for (InventoryRecord record : records) {
            LocalDate date = record.getCreateTime().toLocalDate();
            int quantity = record.getQuantity();
            // 入库为正，出库为负
            int change = "入库".equals(record.getType()) ? quantity : -quantity;
            
            dailyChanges.put(date, dailyChanges.getOrDefault(date, 0) + change);
        }
        
        return dailyChanges;
    }
    
    /**
     * 计算平均每日消耗量
     */
    private double calculateAverageDailyConsumption(Map<LocalDate, Integer> dailyChanges) {
        if (dailyChanges.isEmpty()) {
            return 0;
        }
        
        int totalConsumption = 0;
        int daysWithConsumption = 0;
        
        for (int change : dailyChanges.values()) {
            // 只计算消耗（负值）
            if (change < 0) {
                totalConsumption += Math.abs(change);
                daysWithConsumption++;
            }
        }
        
        return daysWithConsumption > 0 ? (double) totalConsumption / daysWithConsumption : 0;
    }
    
    /**
     * 获取当前库存
     */
    private int getCurrentStock(Long materialId) {
        QueryWrapper<InventoryRecord> inQuery = new QueryWrapper<>();
        inQuery.eq("material_id", materialId);
        inQuery.eq("type", "入库");
        inQuery.eq("is_deleted", 0);
        
        QueryWrapper<InventoryRecord> outQuery = new QueryWrapper<>();
        outQuery.eq("material_id", materialId);
        outQuery.eq("type", "出库");
        outQuery.eq("is_deleted", 0);
        
        int totalIn = inventoryRecordService.list(inQuery).stream()
                .mapToInt(InventoryRecord::getQuantity).sum();
        int totalOut = inventoryRecordService.list(outQuery).stream()
                .mapToInt(InventoryRecord::getQuantity).sum();
        
        return totalIn - totalOut;
    }
    
    /**
     * 获取所有材料的库存预警信息
     */
    public Map<String, Object> getAllInventoryWarnings() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取所有材料
            QueryWrapper<Material> materialQuery = new QueryWrapper<>();
            materialQuery.eq("is_deleted", 0);
            List<Material> materials = materialService.list(materialQuery);
            
            List<Map<String, Object>> warnings = new ArrayList<>();
            
            for (Material material : materials) {
                Map<String, Object> prediction = predictInventory(material.getId(), 7);
                if ((Boolean) prediction.getOrDefault("warning", false)) {
                    Map<String, Object> warningInfo = new HashMap<>();
                    warningInfo.put("materialId", material.getId());
                    warningInfo.put("materialName", material.getName());
                    warningInfo.put("currentStock", prediction.get("currentStock"));
                    warningInfo.put("avgDailyConsumption", prediction.get("avgDailyConsumption"));
                    warningInfo.put("predictions", prediction.get("predictions"));
                    warnings.add(warningInfo);
                }
            }
            
            result.put("code", 200);
            result.put("msg", "success");
            result.put("warnings", warnings);
            result.put("warningCount", warnings.size());
            
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取预警信息失败: " + e.getMessage());
        }
        
        return result;
    }
}



