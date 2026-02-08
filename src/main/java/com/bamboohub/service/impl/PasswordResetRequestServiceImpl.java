package com.bamboohub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bamboohub.entity.PasswordResetRequest;
import com.bamboohub.mapper.PasswordResetRequestMapper;
import com.bamboohub.service.PasswordResetRequestService;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetRequestServiceImpl extends ServiceImpl<PasswordResetRequestMapper, PasswordResetRequest> implements PasswordResetRequestService {
}



