package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.dto.InventoryRecordDTO;
import com.bamboohub.dto.LifecycleStatusDTO;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.Project;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.service.MaterialService;
import com.bamboohub.service.ProjectService;
import com.bamboohub.vo.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 库存记录控制器
 * 提供库存入库、出库、归还、报废等操作的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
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
     * 将 InventoryRecord 转换为 InventoryRecordDTO
     */
    private InventoryRecordDTO convertToDTO(InventoryRecord record) {
        InventoryRecordDTO dto = new InventoryRecordDTO();
        BeanUtils.copyProperties(record, dto);

        // 计算总价
        if (record.getUnitPrice() != null && record.getQuantity() != null) {
            dto.setTotalPrice(record.getUnitPrice().multiply(record.getQuantity()));
        } else {
            dto.setTotalPrice(BigDecimal.ZERO);
        }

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

        // 获取操作员名称（简化处理）
        if (record.getOperatorId() != null) {
            dto.setOperatorName("用户-" + record.getOperatorId());
        }

        // 计算剩余数量（用于出库记录）
        if ("consume".equals(record.getType())) {
            dto.setRemainingQuantity(record.getRemainingQuantity());
        }

        return dto;
    }

    /**
     * 分页查询库存记录列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer limit,
                                   @RequestParam(required = false) String type,
                                   @RequestParam(required = false) String materialName,
                                   @RequestParam(required = false) String projectName,
                                   @RequestParam(required = false) String startDate,
                                   @RequestParam(required = false) String endDate) {
        Page<InventoryRecord> pageParam = new Page<>(page, limit);
        QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            queryWrapper.eq("type", type);
        }

        // 日期范围筛选
        if (startDate != null && !startDate.isEmpty()) {
            queryWrapper.ge("create_time", startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            queryWrapper.le("create_time", endDate + " 23:59:59");
        }

        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<InventoryRecord> result = inventoryRecordService.page(pageParam, queryWrapper);

        // 转换为DTO，包含材料名称和项目名称
        List<InventoryRecordDTO> dtoList = new ArrayList<>();
        for (InventoryRecord record : result.getRecords()) {
            dtoList.add(convertToDTO(record));
        }

        // 在内存中过滤材料名称和项目名称
        if (materialName != null && !materialName.isEmpty()) {
            dtoList = dtoList.stream()
                .filter(dto -> dto.getMaterialName() != null && 
                       dto.getMaterialName().toLowerCase().contains(materialName.toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (projectName != null && !projectName.isEmpty()) {
            dtoList = dtoList.stream()
                .filter(dto -> dto.getProjectName() != null && 
                       dto.getProjectName().toLowerCase().contains(projectName.toLowerCase()))
                .collect(Collectors.toList());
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

        Map<String, Object> response = new HashMap<>();
        if (inventoryRecord != null) {
            InventoryRecordDTO dto = convertToDTO(inventoryRecord);
            response.put("code", 200);
            response.put("msg", "success");
            response.put("data", dto);
        } else {
            response.put("code", 404);
            response.put("msg", "记录不存在");
            response.put("data", null);
        }

        return response;
    }

    /**
     * 采购入库
     */
    @PostMapping("/purchase")
    public Result purchaseInbound(@RequestBody InventoryRecordDTO dto) {
        return inventoryRecordService.purchaseInbound(dto);
    }

    /**
     * 归还入库
     */
    @PostMapping("/return-in")
    public Result returnInbound(@RequestBody InventoryRecordDTO dto) {
        return inventoryRecordService.returnInbound(dto);
    }

    /**
     * 领用出库
     */
    @PostMapping("/consume")
    public Result consumeOutbound(@RequestBody InventoryRecordDTO dto) {
        return inventoryRecordService.consumeOutbound(dto);
    }

    /**
     * 项目归还
     */
    @PostMapping("/return-out")
    public Result returnFromProject(@RequestBody InventoryRecordDTO dto) {
        return inventoryRecordService.returnFromProject(dto);
    }

    /**
     * 报废处理
     */
    @PostMapping("/scrap")
    public Result scrapMaterial(@RequestBody InventoryRecordDTO dto) {
        return inventoryRecordService.scrapMaterial(dto);
    }

    /**
     * 更新生命周期状态
     */
    @PutMapping("/lifecycle/{id}")
    public Result updateLifecycleStatus(@PathVariable Long id, 
                                        @RequestBody LifecycleStatusDTO dto) {
        return inventoryRecordService.updateLifecycleStatus(
            id, 
            dto.getStatus(), 
            dto.getConsumedQuantity(), 
            dto.getReturnedQuantity(), 
            dto.getScrappedQuantity()
        );
    }

    /**
     * 获取库存统计
     */
    @GetMapping("/statistics")
    public Result getStockStatistics() {
        return inventoryRecordService.getStockStatistics();
    }

    /**
     * 获取过期预警
     */
    @GetMapping("/expiry-warning")
    public Result getExpiryWarning(@RequestParam(defaultValue = "90") int days) {
        return inventoryRecordService.getExpiryWarning(days);
    }

    /**
     * 获取项目材料使用情况
     */
    @GetMapping("/project-usage/{projectId}")
    public Result getProjectMaterialUsage(@PathVariable Long projectId) {
        return inventoryRecordService.getProjectMaterialUsage(projectId);
    }

    /**
     * 获取材料当前库存
     */
    @GetMapping("/stock/{materialId}")
    public Result getCurrentStock(@PathVariable Long materialId) {
        BigDecimal stock = inventoryRecordService.getCurrentStock(materialId);
        return Result.success(stock);
    }

    /**
     * 获取项目下的出库记录
     */
    @GetMapping("/project/{projectId}/records")
    public Result getConsumeRecordsByProject(@PathVariable Long projectId) {
        List<InventoryRecord> records = inventoryRecordService.getConsumeRecordsByProject(projectId);
        List<InventoryRecordDTO> dtoList = records.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return Result.success(dtoList);
    }

    /**
     * 获取材料的批次库存列表
     */
    @GetMapping("/batch-stock/{materialId}")
    public Result getBatchStockByMaterial(@PathVariable Long materialId) {
        return inventoryRecordService.getBatchStockByMaterial(materialId);
    }

    /**
     * 更新库存记录
     */
    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody InventoryRecordDTO dto) {
        InventoryRecord record = new InventoryRecord();
        BeanUtils.copyProperties(dto, record);

        boolean result = inventoryRecordService.updateById(record);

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
