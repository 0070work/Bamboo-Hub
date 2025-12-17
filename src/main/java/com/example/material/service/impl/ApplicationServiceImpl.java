package com.example.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.material.entity.Application;
import com.example.material.mapper.ApplicationMapper;
import com.example.material.service.ApplicationService;
import org.springframework.stereotype.Service;

@Service
public class ApplicationServiceImpl extends ServiceImpl<ApplicationMapper, Application> implements ApplicationService {
}