package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bamboohub.entity.Project;
import com.bamboohub.mapper.ProjectMapper;
import com.bamboohub.service.ProjectService;
import org.springframework.stereotype.Service;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {
}



