package com.example.material.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.material.entity.PasswordResetRequest;
import com.example.material.mapper.PasswordResetRequestMapper;
import com.example.material.service.PasswordResetRequestService;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetRequestServiceImpl extends ServiceImpl<PasswordResetRequestMapper, PasswordResetRequest> implements PasswordResetRequestService {
}