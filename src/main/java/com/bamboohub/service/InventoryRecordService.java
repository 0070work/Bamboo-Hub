package com.bamboohub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bamboohub.dto.InventoryRecordDTO;
import com.bamboohub.entity.InventoryRecord;
import com.bamboohub.vo.Result;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存记录服务接口
 * 提供库存的入库、出库、归还、报废等操作及库存查询统计功能
 *
 * @author bamboohub
 * @since 1.0.0
 */
public interface InventoryRecordService extends IService<InventoryRecord> {

    /**
     * 采购入库
     * @param dto 入库信息
     * @return 结果
     */
    Result purchaseInbound(InventoryRecordDTO dto);

    /**
     * 归还入库
     * @param dto 入库信息
     * @return 结果
     */
    Result returnInbound(InventoryRecordDTO dto);

    /**
     * 领用出库
     * @param dto 出库信息
     * @return 结果
     */
    Result consumeOutbound(InventoryRecordDTO dto);

    /**
     * 项目归还
     * @param dto 归还信息
     * @return 结果
     */
    Result returnFromProject(InventoryRecordDTO dto);

    /**
     * 报废处理
     * @param dto 报废信息
     * @return 结果
     */
    Result scrapMaterial(InventoryRecordDTO dto);

    /**
     * 更新材料生命周期状态
     * @param recordId 记录ID
     * @param status 状态
     * @param consumedQty 已消耗数量
     * @param returnedQty 已归还数量
     * @param scrappedQty 已报废数量
     * @return 结果
     */
    Result updateLifecycleStatus(Long recordId, String status,
                                 BigDecimal consumedQty, BigDecimal returnedQty,
                                 BigDecimal scrappedQty);

    /**
     * 获取库存统计
     * @return 库存统计
     */
    Result getStockStatistics();

    /**
     * 获取过期预警列表
     * @param days 预警天数
     * @return 过期预警列表
     */
    Result getExpiryWarning(int days);

    /**
     * 获取项目材料使用情况
     * @param projectId 项目ID
     * @return 项目材料使用情况
     */
    Result getProjectMaterialUsage(Long projectId);

    /**
     * 获取材料当前库存
     * @param materialId 材料ID
     * @return 库存数量
     */
    BigDecimal getCurrentStock(Long materialId);

    /**
     * 检查库存是否充足
     * @param materialId 材料ID
     * @param quantity 需要数量
     * @return 是否充足
     */
    boolean checkStockEnough(Long materialId, BigDecimal quantity);

    /**
     * 获取项目下的出库记录
     * @param projectId 项目ID
     * @return 出库记录列表
     */
    List<InventoryRecord> getConsumeRecordsByProject(Long projectId);

    /**
     * 获取材料的批次库存列表
     * @param materialId 材料ID
     * @return 批次库存列表
     */
    Result getBatchStockByMaterial(Long materialId);
}
