package com.example.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.material.entity.Material;
import com.example.material.mapper.MaterialMapper;
import com.example.material.service.MaterialService;
import org.springframework.stereotype.Service;

@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {
}