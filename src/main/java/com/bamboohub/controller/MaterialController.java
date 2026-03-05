package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.InventoryBatch;
import com.bamboohub.entity.Material;
import com.bamboohub.service.InventoryBatchService;
import com.bamboohub.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private InventoryBatchService inventoryBatchService;
    
    /**
     * 分页查询材料列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) String type,
                                   @RequestParam(required = false) String brand,
                                   @RequestParam(required = false) String color,
                                   @RequestParam(required = false) String batchNumber) {
        Page<Material> pageParam = new Page<>(page, limit);
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(qw -> qw
                .like("name", keyword)
                .or().like("type", keyword)
                .or().like("brand", keyword)
                .or().like("color", keyword)
                .or().like("batch_number", keyword)
            );
        } else {
            if (name != null && !name.isEmpty()) {
                queryWrapper.like("name", name);
            }
            if (type != null && !type.isEmpty()) {
                queryWrapper.eq("type", type);
            }
            if (brand != null && !brand.isEmpty()) {
                queryWrapper.eq("brand", brand);
            }
            if (color != null && !color.isEmpty()) {
                queryWrapper.like("color", color);
            }
            if (batchNumber != null && !batchNumber.isEmpty()) {
                queryWrapper.eq("batch_number", batchNumber);
            }
        }
        
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");
        
        Page<Material> result = materialService.page(pageParam, queryWrapper);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", result.getRecords());
        response.put("count", result.getTotal());
        
        return response;
    }
    
    /**
     * 根据ID获取材料详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Material material = materialService.getById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", material);

        return response;
    }

    /**
     * 获取材料库存列表（包含库存数量）
     */
    @GetMapping("/stock/list")
    public Map<String, Object> getMaterialStockList(@RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "10") Integer limit,
                                                     @RequestParam(required = false) String keyword) {
        Page<Material> pageParam = new Page<>(page, limit);
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(qw -> qw
                .like("name", keyword)
                .or().like("type", keyword)
                .or().like("brand", keyword)
            );
        }

        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<Material> result = materialService.page(pageParam, queryWrapper);

        // 为每个材料添加库存数量
        List<Map<String, Object>> recordsWithStock = result.getRecords().stream().map(material -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", material.getId());
            map.put("name", material.getName());
            map.put("type", material.getType());
            map.put("brand", material.getBrand());
            map.put("color", material.getColor());
            map.put("weight", material.getWeight());
            map.put("meltingPoint", material.getMeltingPoint());
            map.put("diameter", material.getDiameter());
            map.put("unitPrice", material.getUnitPrice());
            map.put("supplierId", material.getSupplierId());
            map.put("description", material.getDescription());
            map.put("createTime", material.getCreateTime());
            map.put("updateTime", material.getUpdateTime());

            // 从批次表计算库存数量
            List<InventoryBatch> batches = inventoryBatchService.getBatchesByMaterialId(material.getId());
            int stockQuantity = batches.stream().mapToInt(InventoryBatch::getQuantity).sum();
            map.put("stockQuantity", stockQuantity);

            return map;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", recordsWithStock);
        response.put("count", result.getTotal());

        return response;
    }

    /**
     * 获取材料库存数量
     */
    @GetMapping("/stock/{materialId}")
    public Map<String, Object> getMaterialStock(@PathVariable Long materialId) {
        List<InventoryBatch> batches = inventoryBatchService.getBatchesByMaterialId(materialId);
        int stockQuantity = batches.stream().mapToInt(InventoryBatch::getQuantity).sum();

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", stockQuantity);

        return response;
    }
    
    /**
     * 获取材料类型列表
     */
    @GetMapping("/types")
    public Map<String, Object> getTypes() {
        QueryWrapper<Material> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.select("DISTINCT type").orderByAsc("type");
        
        // 获取所有不重复的材料类型
        java.util.List<Material> materials = materialService.list(queryWrapper);
        java.util.List<String> types = materials.stream()
            .map(Material::getType)
            .filter(type -> type != null && !type.isEmpty())
            .distinct()
            .sorted()
            .collect(java.util.stream.Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", types);
        
        return response;
    }
    
    /**
     * 添加材料
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Material material) {
        boolean result = materialService.save(material);
        
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 200);
            response.put("msg", "添加成功");
        } else {
            response.put("code", 500);
            response.put("msg", "添加失败");
        }
        
        return response;
    }
    
    /**
     * 更新材料
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Material material) {
        boolean result = materialService.updateById(material);
        
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 200);
            response.put("msg", "更新成功");
        } else {
            response.put("code", 500);
            response.put("msg", "更新失败");
        }
        
        return response;
    }
    
    /**
     * 删除材料
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean result = materialService.removeById(id);
        
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 200);
            response.put("msg", "删除成功");
        } else {
            response.put("code", 500);
            response.put("msg", "删除失败");
        }
        
        return response;
    }
}



