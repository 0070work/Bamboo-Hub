package com.example.material.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.material.entity.Application;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApplicationMapper extends BaseMapper<Application> {
}