package com.bamboohub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bamboohub.entity.InventoryBatch;
import java.util.List;

public interface InventoryBatchService extends IService<InventoryBatch> {
    
    /**
     * 查询所有过期的批次
     * @return 过期批次列表
     */
    List<InventoryBatch> getExpiredBatches();
    
    /**
     * 查询即将过期的批次（7 天内）
     * @return 即将过期批次列表
     */
    List<InventoryBatch> getExpiringSoonBatches();
    
    /**
     * 根据材料 ID 查询批次列表
     * @param materialId 材料 ID
     * @return 批次列表
     */
    List<InventoryBatch> getBatchesByMaterialId(Long materialId);
}
