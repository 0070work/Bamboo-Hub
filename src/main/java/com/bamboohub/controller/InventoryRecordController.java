package com.bamboohub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.entity.Material;
import com.bamboohub.entity.Project;
import com.bamboohub.entity.InventoryBatch;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.service.MaterialService;
import com.bamboohub.service.ProjectService;
import com.bamboohub.service.InventoryBatchService;
import com.bamboohub.dto.InventoryRecordDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/inventory")
public class InventoryRecordController {

    @Autowired
    private InventoryRecordService inventoryRecordService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private InventoryBatchService inventoryBatchService;

    /**
     * 将 InventoryRecord 转换为 InventoryRecordDTO
     */
    private InventoryRecordDTO convertToDTO(InventoryRecord record) {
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
        dto.setOperatorId(record.getOperatorId());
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

        // 获取操作员名称（简化处理）
        if (record.getOperatorId() != null) {
            dto.setOperatorName("用户-" + record.getOperatorId());
        }

        // 获取仓库位置 - 通过批次ID关联
        if (record.getBatchId() != null) {
            InventoryBatch batch = inventoryBatchService.getById(record.getBatchId());
            if (batch != null && batch.getWarehouseLocation() != null) {
                dto.setWarehouseLocation(batch.getWarehouseLocation());
            } else {
                dto.setWarehouseLocation("-");
            }
        } else {
            // 如果没有批次ID，尝试获取该材料的第一个批次的库位
            if (record.getMaterialId() != null) {
                List<InventoryBatch> batches = inventoryBatchService.lambdaQuery()
                        .eq(InventoryBatch::getMaterialId, record.getMaterialId())
                        .eq(InventoryBatch::getDeleted, 0)
                        .orderByDesc(InventoryBatch::getCreateTime)
                        .list();
                if (!batches.isEmpty() && batches.get(0).getWarehouseLocation() != null) {
                    dto.setWarehouseLocation(batches.get(0).getWarehouseLocation());
                } else {
                    dto.setWarehouseLocation("-");
                }
            } else {
                dto.setWarehouseLocation("-");
            }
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
                                   @RequestParam(required = false) String projectName) {
        Page<InventoryRecord> pageParam = new Page<>(page, limit);
        QueryWrapper<InventoryRecord> queryWrapper = new QueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            queryWrapper.like("type", type);
        }

        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<InventoryRecord> result = inventoryRecordService.page(pageParam, queryWrapper);

        // 转换为DTO，包含材料名称和项目名称
        List<InventoryRecordDTO> dtoList = new ArrayList<>();
        for (InventoryRecord record : result.getRecords()) {
            dtoList.add(convertToDTO(record));
        }

        // 在内存中过滤材料名称和项目名称（因为这两个字段在关联表中）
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

        // 转换为DTO，包含材料名称和项目名称
        InventoryRecordDTO dto = null;
        if (inventoryRecord != null) {
            dto = convertToDTO(inventoryRecord);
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
        // 设置操作员为当前用户（这里简化处理，实际应该从 JWT token 中获取）
        inventoryRecord.setOperatorId(1L);

        // 如果单价为空，设置默认值
        if (inventoryRecord.getUnitPrice() == null) {
            inventoryRecord.setUnitPrice(java.math.BigDecimal.ZERO);
        }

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

    /**
     * 获取库存统计
     */
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit) {

        // 获取所有材料
        List<Material> materials = materialService.list();

        // 统计信息
        int totalMaterials = materials.size();
        double totalStock = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        int lowStockCount = 0;

        // 类型分布和品牌分布
        Map<String, Double> typeDistributionMap = new HashMap<>();
        Map<String, Double> brandDistributionMap = new HashMap<>();

        // 材料库存明细列表
        List<Map<String, Object>> materialStatsList = new ArrayList<>();

        for (Material material : materials) {
            // 获取该材料的库存批次
            List<InventoryBatch> batches = inventoryBatchService.lambdaQuery()
                    .eq(InventoryBatch::getMaterialId, material.getId())
                    .eq(InventoryBatch::getDeleted, 0)
                    .list();

            // 计算总库存
            double stockQuantity = batches.stream()
                    .mapToDouble(InventoryBatch::getQuantity)
                    .sum();

            // 计算即将过期的批次数量
            long nearExpiryCount = batches.stream()
                    .filter(batch -> {
                        if (batch.getExpiryDate() == null) return false;
                        long daysUntilExpiry = ChronoUnit.DAYS.between(
                                LocalDate.now(), batch.getExpiryDate());
                        return daysUntilExpiry >= 0 && daysUntilExpiry <= 30;
                    })
                    .count();

            // 计算库存价值
            BigDecimal unitPrice = material.getUnitPrice() != null ? material.getUnitPrice() : BigDecimal.ZERO;
            BigDecimal totalMaterialValue = unitPrice.multiply(BigDecimal.valueOf(stockQuantity));

            // 累加统计
            totalStock += stockQuantity;
            totalValue = totalValue.add(totalMaterialValue);
            if (stockQuantity < 10) {
                lowStockCount++;
            }

            // 类型分布
            String type = material.getType() != null ? material.getType() : "其他";
            typeDistributionMap.put(type, typeDistributionMap.getOrDefault(type, 0.0) + stockQuantity);

            // 品牌分布
            String brand = material.getBrand() != null ? material.getBrand() : "其他";
            brandDistributionMap.put(brand, brandDistributionMap.getOrDefault(brand, 0.0) + stockQuantity);

            // 构建材料统计信息
            Map<String, Object> materialStat = new HashMap<>();
            materialStat.put("materialId", material.getId());
            materialStat.put("materialName", material.getName());
            materialStat.put("type", type);
            materialStat.put("brand", brand);
            materialStat.put("color", material.getColor());
            materialStat.put("stockQuantity", stockQuantity);
            materialStat.put("unitPrice", unitPrice);
            materialStat.put("totalValue", totalMaterialValue);
            materialStat.put("batchCount", batches.size());
            materialStat.put("nearExpiryCount", nearExpiryCount);

            materialStatsList.add(materialStat);
        }

        // 转换类型分布为图表数据格式
        List<Map<String, Object>> typeDistribution = new ArrayList<>();
        for (Map.Entry<String, Double> entry : typeDistributionMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            typeDistribution.add(item);
        }

        // 转换品牌分布为图表数据格式
        List<Map<String, Object>> brandDistribution = new ArrayList<>();
        for (Map.Entry<String, Double> entry : brandDistributionMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            brandDistribution.add(item);
        }

        // 分页处理
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, materialStatsList.size());
        List<Map<String, Object>> paginatedList = materialStatsList.subList(start, end);

        // 构建响应
        Map<String, Object> data = new HashMap<>();
        data.put("totalMaterials", totalMaterials);
        data.put("totalStock", totalStock);
        data.put("totalValue", totalValue);
        data.put("lowStockCount", lowStockCount);
        data.put("list", paginatedList);
        data.put("total", materialStatsList.size());
        data.put("typeDistribution", typeDistribution);
        data.put("brandDistribution", brandDistribution);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("msg", "success");
        response.put("data", data);

        return response;
    }
}
