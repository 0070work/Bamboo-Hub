package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bamboohub.dto.InventoryRecordDTO;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.mapper.InventoryRecordMapper;
import com.bamboohub.service.InventoryRecordService;
import com.bamboohub.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class InventoryRecordServiceImpl extends ServiceImpl<InventoryRecordMapper, InventoryRecord> implements InventoryRecordService {

    @Autowired
    private InventoryRecordMapper inventoryRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result purchaseInbound(InventoryRecordDTO dto) {
        try {
            InventoryRecord record = new InventoryRecord();
            BeanUtils.copyProperties(dto, record);
            record.setType("purchase");
            record.setStatus("completed");
            record.setConsumedQuantity(BigDecimal.ZERO);
            record.setReturnedQuantity(BigDecimal.ZERO);
            record.setScrappedQuantity(BigDecimal.ZERO);

            // 设置单位默认为kg
            if (record.getUnit() == null || record.getUnit().isEmpty()) {
                record.setUnit("kg");
            }

            // 设置操作员ID（简化处理，使用固定值1，实际应从登录用户获取）
            if (record.getOperatorId() == null) {
                record.setOperatorId(1L);
            }

            // 自动生成批次号（如果未提供）
            if (record.getBatchNumber() == null || record.getBatchNumber().isEmpty()) {
                record.setBatchNumber(generateBatchNumber());
            }

            save(record);
            log.info("采购入库成功: materialId={}, quantity={}, batchNumber={}", 
                    record.getMaterialId(), record.getQuantity(), record.getBatchNumber());
            return Result.success("采购入库成功", record);
        } catch (Exception e) {
            log.error("采购入库失败", e);
            return Result.error("采购入库失败: " + e.getMessage());
        }
    }

    /**
     * 生成批次号
     * 格式：BATCH + 年月日 + 6位随机数
     */
    private String generateBatchNumber() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String dateStr = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", (int) (Math.random() * 1000000));
        return "BATCH" + dateStr + randomStr;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result returnInbound(InventoryRecordDTO dto) {
        try {
            // 检查父记录是否存在
            if (dto.getParentRecordId() == null) {
                return Result.error("请指定原出库记录");
            }

            InventoryRecord parentRecord = getById(dto.getParentRecordId());
            if (parentRecord == null) {
                return Result.error("原出库记录不存在");
            }

            // 检查归还数量是否合理
            BigDecimal remaining = parentRecord.getRemainingQuantity();
            if (dto.getQuantity().compareTo(remaining) > 0) {
                return Result.error("归还数量不能超过剩余数量: " + remaining);
            }

            // 创建归还入库记录
            InventoryRecord record = new InventoryRecord();
            BeanUtils.copyProperties(dto, record);
            record.setType("return_in");
            record.setStatus("completed");
            record.setMaterialId(parentRecord.getMaterialId());
            record.setBatchNumber(parentRecord.getBatchNumber());
            record.setUnitPrice(parentRecord.getUnitPrice());
            record.setConsumedQuantity(BigDecimal.ZERO);
            record.setReturnedQuantity(BigDecimal.ZERO);
            record.setScrappedQuantity(BigDecimal.ZERO);

            if (record.getUnit() == null || record.getUnit().isEmpty()) {
                record.setUnit("kg");
            }

            // 设置操作员ID（简化处理，使用固定值1，实际应从登录用户获取）
            if (record.getOperatorId() == null) {
                record.setOperatorId(1L);
            }

            save(record);

            // 更新原出库记录的归还数量
            BigDecimal newReturnedQty = parentRecord.getReturnedQuantity().add(dto.getQuantity());
            parentRecord.setReturnedQuantity(newReturnedQty);
            parentRecord.updateLifecycleStatus();
            updateById(parentRecord);

            log.info("归还入库成功: materialId={}, quantity={}", record.getMaterialId(), record.getQuantity());
            return Result.success("归还入库成功", record);
        } catch (Exception e) {
            log.error("归还入库失败", e);
            return Result.error("归还入库失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result consumeOutbound(InventoryRecordDTO dto) {
        try {
            // 检查库存是否充足
            if (!checkStockEnough(dto.getMaterialId(), dto.getQuantity())) {
                BigDecimal currentStock = getCurrentStock(dto.getMaterialId());
                return Result.error("库存不足，当前库存: " + currentStock + " kg");
            }

            InventoryRecord record = new InventoryRecord();
            BeanUtils.copyProperties(dto, record);
            record.setType("consume");
            record.setStatus("in_use");
            record.setConsumedQuantity(BigDecimal.ZERO);
            record.setReturnedQuantity(BigDecimal.ZERO);
            record.setScrappedQuantity(BigDecimal.ZERO);

            if (record.getUnit() == null || record.getUnit().isEmpty()) {
                record.setUnit("kg");
            }

            // 设置操作员ID（简化处理，使用固定值1，实际应从登录用户获取）
            if (record.getOperatorId() == null) {
                record.setOperatorId(1L);
            }

            save(record);
            log.info("领用出库成功: materialId={}, quantity={}, projectId={}",
                    record.getMaterialId(), record.getQuantity(), record.getProjectId());
            return Result.success("领用出库成功", record);
        } catch (Exception e) {
            log.error("领用出库失败", e);
            return Result.error("领用出库失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result returnFromProject(InventoryRecordDTO dto) {
        // 项目归还与归还入库逻辑相同
        return returnInbound(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result scrapMaterial(InventoryRecordDTO dto) {
        try {
            // 检查库存是否充足
            if (!checkStockEnough(dto.getMaterialId(), dto.getQuantity())) {
                BigDecimal currentStock = getCurrentStock(dto.getMaterialId());
                return Result.error("库存不足，当前库存: " + currentStock + " kg");
            }

            InventoryRecord record = new InventoryRecord();
            BeanUtils.copyProperties(dto, record);
            record.setType("scrap");
            record.setStatus("completed");
            record.setConsumedQuantity(BigDecimal.ZERO);
            record.setReturnedQuantity(BigDecimal.ZERO);
            record.setScrappedQuantity(dto.getQuantity());

            if (record.getUnit() == null || record.getUnit().isEmpty()) {
                record.setUnit("kg");
            }

            // 设置操作员ID（简化处理，使用固定值1，实际应从登录用户获取）
            if (record.getOperatorId() == null) {
                record.setOperatorId(1L);
            }

            save(record);
            log.info("报废处理成功: materialId={}, quantity={}", record.getMaterialId(), record.getQuantity());
            return Result.success("报废处理成功", record);
        } catch (Exception e) {
            log.error("报废处理失败", e);
            return Result.error("报废处理失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateLifecycleStatus(Long recordId, String status,
                                        BigDecimal consumedQty, BigDecimal returnedQty,
                                        BigDecimal scrappedQty) {
        try {
            InventoryRecord record = getById(recordId);
            if (record == null) {
                return Result.error("记录不存在");
            }

            if (!"consume".equals(record.getType())) {
                return Result.error("只能更新出库记录的生命周期状态");
            }

            // 检查数量是否合理
            BigDecimal total = consumedQty.add(returnedQty).add(scrappedQty);
            if (total.compareTo(record.getQuantity()) > 0) {
                return Result.error("消耗+归还+报废的总量不能超过出库数量");
            }

            record.setConsumedQuantity(consumedQty);
            record.setReturnedQuantity(returnedQty);
            record.setScrappedQuantity(scrappedQty);
            record.setStatus(status);

            updateById(record);
            log.info("生命周期状态更新成功: recordId={}, status={}", recordId, status);
            return Result.success("状态更新成功", record);
        } catch (Exception e) {
            log.error("更新生命周期状态失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @Override
    public Result getStockStatistics() {
        try {
            List<Map<String, Object>> statistics = inventoryRecordMapper.selectStockStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取库存统计失败", e);
            return Result.error("获取库存统计失败: " + e.getMessage());
        }
    }

    @Override
    public Result getExpiryWarning(int days) {
        try {
            List<InventoryRecord> warnings = inventoryRecordMapper.selectExpiryWarning(days);
            return Result.success(warnings);
        } catch (Exception e) {
            log.error("获取过期预警失败", e);
            return Result.error("获取过期预警失败: " + e.getMessage());
        }
    }

    @Override
    public Result getProjectMaterialUsage(Long projectId) {
        try {
            List<Map<String, Object>> usage = inventoryRecordMapper.selectProjectMaterialUsage(projectId);
            return Result.success(usage);
        } catch (Exception e) {
            log.error("获取项目材料使用情况失败", e);
            return Result.error("获取项目材料使用情况失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getCurrentStock(Long materialId) {
        return inventoryRecordMapper.selectCurrentStock(materialId);
    }

    @Override
    public boolean checkStockEnough(Long materialId, BigDecimal quantity) {
        BigDecimal currentStock = getCurrentStock(materialId);
        return currentStock.compareTo(quantity) >= 0;
    }

    @Override
    public List<InventoryRecord> getConsumeRecordsByProject(Long projectId) {
        return inventoryRecordMapper.selectConsumeRecordsByProject(projectId);
    }

    @Override
    public Result getBatchStockByMaterial(Long materialId) {
        try {
            List<Map<String, Object>> batchStock = inventoryRecordMapper.selectBatchStockByMaterial(materialId);
            return Result.success(batchStock);
        } catch (Exception e) {
            log.error("获取材料批次库存失败", e);
            return Result.error("获取批次库存失败: " + e.getMessage());
        }
    }
}
