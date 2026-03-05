package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bamboohub.entity.MaterialApplication;
import com.bamboohub.mapper.MaterialApplicationMapper;
import com.bamboohub.service.MaterialApplicationService;
import org.springframework.stereotype.Service;

@Service
public class MaterialApplicationServiceImpl extends ServiceImpl<MaterialApplicationMapper, MaterialApplication> implements MaterialApplicationService {
}
