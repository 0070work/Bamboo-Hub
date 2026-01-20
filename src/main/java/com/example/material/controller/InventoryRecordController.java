package com.example.material.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.material.entity.InventoryRecord;
import com.example.material.entity.Material;
import com.example.material.entity.Project;
import com.example.material.service.InventoryRecordService;
import com.example.material.service.MaterialService;
import com.example.material.service.ProjectService;
import com.example.material.dto.InventoryRecordDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/inventory")
public class InventoryRecordController {
    
    @Autowired
    private InventoryRecordService inventoryRecordService;
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private ProjectService projectService;
    
    /**
     * 分页查询库存记录列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String type) {
        Page<InventoryRecord> pageParam = new Page<>(page, limit);
        QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();
        
        if (type != null && !type.isEmpty()) {
            queryWrapper.like("type", type);
        }
        
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");
        
        Page<InventoryRecord> result = inventoryRecordService.page(pageParam, queryWrapper);
        
        // 转换为DTO，包含材料名称和项目名称
        List<InventoryRecordDTO> dtoList = new ArrayList<>();
        for (InventoryRecord record : result.getRecords()) {
            InventoryRecordDTO dto = new InventoryRecordDTO();
            // 复制原有属性
            dto.setId(record.getId());
            dto.setMaterialId(record.getMaterialId());
            dto.setType(record.getType());
            dto.setQuantity(record.getQuantity());
            dto.setUnit(record.getUnit());
            dto.setUnitPrice(record.getUnitPrice());
            dto.setTotalPrice(record.getTotalPrice());
            dto.setProjectId(record.getProjectId());
            dto.setOperator(record.getOperator());
            dto.setRemark(record.getRemark());
            dto.setCreateTime(record.getCreateTime());
            dto.setUpdateTime(record.getUpdateTime());
            dto.setDeleted(record.getDeleted());
            
            // 获取材料名称
            if (record.getMaterialId() != null) {
                Material material = materialService.getById(record.getMaterialId());
                if (material != null) {
                    dto.setMaterialName(material.getName());
                }
            }
            
            // 获取项目名称
            if (record.getProjectId() != null) {
                Project project = projectService.getById(record.getProjectId());
                if (project != null) {
                    dto.setProjectName(project.getName());
                }
            }
            
            dtoList.add(dto);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", dtoList);
        response.put("count", result.getTotal());
        
        return response;
    }
    
    /**
     * 根据ID获取库存记录详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        InventoryRecord inventoryRecord = inventoryRecordService.getById(id);
        
        // 转换为DTO，包含材料名称和项目名称
        InventoryRecordDTO dto = new InventoryRecordDTO();
        if (inventoryRecord != null) {
            // 复制原有属性
            dto.setId(inventoryRecord.getId());
            dto.setMaterialId(inventoryRecord.getMaterialId());
            dto.setType(inventoryRecord.getType());
            dto.setQuantity(inventoryRecord.getQuantity());
            dto.setUnit(inventoryRecord.getUnit());
            dto.setUnitPrice(inventoryRecord.getUnitPrice());
            dto.setTotalPrice(inventoryRecord.getTotalPrice());
            dto.setProjectId(inventoryRecord.getProjectId());
            dto.setOperator(inventoryRecord.getOperator());
            dto.setRemark(inventoryRecord.getRemark());
            dto.setCreateTime(inventoryRecord.getCreateTime());
            dto.setUpdateTime(inventoryRecord.getUpdateTime());
            dto.setDeleted(inventoryRecord.getDeleted());
            
            // 获取材料名称
            if (inventoryRecord.getMaterialId() != null) {
                Material material = materialService.getById(inventoryRecord.getMaterialId());
                if (material != null) {
                    dto.setMaterialName(material.getName());
                }
            }
            
            // 获取项目名称
            if (inventoryRecord.getProjectId() != null) {
                Project project = projectService.getById(inventoryRecord.getProjectId());
                if (project != null) {
                    dto.setProjectName(project.getName());
                }
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", dto);
        
        return response;
    }
    
    /**
     * 添加库存记录
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody InventoryRecord inventoryRecord, HttpServletRequest request) {
        // 设置操作员为当前用户（这里简化处理，实际应该从JWT token中获取）
        inventoryRecord.setOperator("admin");
        
        boolean result = inventoryRecordService.save(inventoryRecord);
        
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
     * 更新库存记录
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody InventoryRecord inventoryRecord) {
        boolean result = inventoryRecordService.updateById(inventoryRecord);
        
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
     * 删除库存记录
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        boolean result = inventoryRecordService.removeById(id);
        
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