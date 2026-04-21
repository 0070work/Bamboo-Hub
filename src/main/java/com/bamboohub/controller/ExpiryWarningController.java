package com.bamboohub.controller;

import com.bamboohub.service.impl.ExpiryWarningServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 过期预警控制器
 * 提供材料过期预警、即将过期材料查询等功能的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/expiry-warning")
public class ExpiryWarningController {
    
    @Autowired
    private ExpiryWarningServiceImpl expiryWarningService;
    
    /**
     * 获取即将过期的材料列表
     */
    @GetMapping("/expiring")
    public Map<String, Object> getExpiringMaterials(
            @RequestParam(defaultValue = "7") int days) {
        return expiryWarningService.getExpiringMaterials(days);
    }
    
    /**
     * 获取已过期的材料列表
     */
    @GetMapping("/expired")
    public Map<String, Object> getExpiredMaterials() {
        return expiryWarningService.getExpiredMaterials();
    }
}



