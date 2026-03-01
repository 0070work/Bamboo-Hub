package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bamboohub.entity.Material;
import com.bamboohub.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class ExpiryWarningServiceImpl {
    
    @Autowired
    private MaterialService materialService;
    
    /**
     * 每天凌晨1点执行过期预警检查
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void checkExpiryWarnings() {
        System.out.println("开始检查材料过期预警: " + LocalDate.now());
        
        // 查询所有设置了有效期的材料
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.isNotNull("expiry_date");
        // 未过期的材料
        queryWrapper.gt("expiry_date", LocalDate.now());
        // 7天内即将过期
        queryWrapper.le("expiry_date", LocalDate.now().plusDays(7));
        
        List<Material> expiringMaterials = materialService.list(queryWrapper);
        
        if (!expiringMaterials.isEmpty()) {
            System.out.println("发现 " + expiringMaterials.size() + " 种材料即将过期:");
            for (Material material : expiringMaterials) {
                long daysToExpiry = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), material.getExpiryDate().toLocalDate());
                System.out.println("- " + material.getName() + " (ID: " + material.getId() + ") 还有 " + daysToExpiry + " 天过期");
                
                // 这里可以添加发送通知的逻辑，比如邮件、短信或系统内消息
                // sendExpiryNotification(material, (int) daysToExpiry);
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
            QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
            queryWrapper.isNotNull("expiry_date");
            // 未过期的材料
            queryWrapper.gt("expiry_date", LocalDate.now());
            // 指定天数内即将过期
            queryWrapper.le("expiry_date", LocalDate.now().plusDays(days));
            queryWrapper.orderByAsc("expiry_date");
            
            List<Material> expiringMaterials = materialService.list(queryWrapper);
            
            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", expiringMaterials);
            result.put("count", expiringMaterials.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取即将过期材料失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 获取已过期的材料列表
     */
    public Map<String, Object> getExpiredMaterials() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
            queryWrapper.isNotNull("expiry_date");
            // 已过期的材料
            queryWrapper.le("expiry_date", LocalDate.now());
            queryWrapper.orderByAsc("expiry_date");
            
            List<Material> expiredMaterials = materialService.list(queryWrapper);
            
            result.put("code", 200);
            result.put("msg", "success");
            result.put("data", expiredMaterials);
            result.put("count", expiredMaterials.size());
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取已过期材料失败: " + e.getMessage());
        }
        
        return result;
    }
}



