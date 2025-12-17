package com.example.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.material.entity.User;
import com.example.material.mapper.UserMapper;
import com.example.material.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}