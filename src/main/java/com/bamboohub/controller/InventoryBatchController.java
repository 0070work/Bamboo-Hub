package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.InventoryBatch;
import com.bamboohub.service.InventoryBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory-batch")
public class InventoryBatchController {
    
    @Autowired
    private InventoryBatchService inventoryBatchService;
    
    /**
     * 分页查询批次列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String batchNumber,
                                   @RequestParam(required = false) Long materialId) {
        Page<InventoryBatch> pageParam = new Page<>(page, limit);
        QueryWrapper<InventoryBatch> queryWrapper = new QueryWrapper<>();
        
        // 根据批次号模糊查询
        if (batchNumber != null && !batchNumber.isEmpty()) {
            queryWrapper.like("batch_number", batchNumber);
        }
        
        // 根据材料 ID 查询
        if (materialId != null) {
            queryWrapper.eq("material_id", materialId);
        }
        
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");
        
        Page<InventoryBatch> result = inventoryBatchService.page(pageParam, queryWrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", result.getRecords());
        response.put("count", result.getTotal());
        
        return response;
    }
    
    /**
     * 根据 ID 获取批次详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        InventoryBatch inventoryBatch = inventoryBatchService.getById(id);
        
        Map<String, Object> response = new HashMap<>();
        if (inventoryBatch != null) {
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", inventoryBatch);
        } else {
            response.put("code", 404);
            response.put("msg", "批次不存在");
        }
        
        return response;
    }
}
