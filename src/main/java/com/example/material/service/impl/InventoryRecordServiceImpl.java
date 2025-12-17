package com.example.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.material.entity.InventoryRecord;
import com.example.material.mapper.InventoryRecordMapper;
import com.example.material.service.InventoryRecordService;
import org.springframework.stereotype.Service;

@Service
public class InventoryRecordServiceImpl extends ServiceImpl<InventoryRecordMapper, InventoryRecord> implements InventoryRecordService {
}