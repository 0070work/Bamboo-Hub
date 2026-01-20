package com.example.material.controller;

import com.example.material.service.impl.ExpiryWarningServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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