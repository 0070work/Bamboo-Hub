package com.example.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.material.entity.Project;
import com.example.material.mapper.ProjectMapper;
import com.example.material.service.ProjectService;
import org.springframework.stereotype.Service;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {
}