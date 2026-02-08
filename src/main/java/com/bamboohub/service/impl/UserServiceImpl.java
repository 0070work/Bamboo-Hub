package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bamboohub.entity.User;
import com.bamboohub.mapper.UserMapper;
import com.bamboohub.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}



