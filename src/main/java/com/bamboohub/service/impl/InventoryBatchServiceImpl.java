package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bamboohub.entity.InventoryBatch;
import com.bamboohub.mapper.InventoryBatchMapper;
import com.bamboohub.service.InventoryBatchService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class InventoryBatchServiceImpl extends ServiceImpl<InventoryBatchMapper, InventoryBatch> implements InventoryBatchService {
    
    @Override
    public List<InventoryBatch> getExpiredBatches() {
        QueryWrapper<InventoryBatch> queryWrapper = new QueryWrapper<>();
        queryWrapper.lt("expiry_date", LocalDate.now());
        queryWrapper.eq("is_deleted", 0);
        return list(queryWrapper);
    }
    
    @Override
    public List<InventoryBatch> getExpiringSoonBatches() {
        QueryWrapper<InventoryBatch> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("expiry_date", LocalDate.now(), LocalDate.now().plusDays(7));
        queryWrapper.eq("is_deleted", 0);
        return list(queryWrapper);
    }
    
    @Override
    public List<InventoryBatch> getBatchesByMaterialId(Long materialId) {
        QueryWrapper<InventoryBatch> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("material_id", materialId);
        queryWrapper.eq("is_deleted", 0);
        queryWrapper.orderByDesc("expiry_date");
        return list(queryWrapper);
    }
}
