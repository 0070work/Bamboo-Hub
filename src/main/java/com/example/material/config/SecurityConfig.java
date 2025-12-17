package com.example.material.config;

import com.example.material.config.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                // 公开接口
                .requestMatchers("/api/user/login", "/api/user/register").permitAll()
                
                // 用户管理接口 - 仅管理员可访问
                .requestMatchers("/api/user/list").hasRole("ADMIN")
                .requestMatchers("/api/user/add").hasRole("ADMIN")
                .requestMatchers("/api/user/update").hasRole("ADMIN")
                .requestMatchers("/api/user/delete/**").hasRole("ADMIN")
                
                // 材料相关接口 - 所有用户都可以访问
                .requestMatchers("/api/material/**").permitAll()
                
                // 供应商相关接口 - 所有用户都可以访问
                .requestMatchers("/api/supplier/**").permitAll()
                
                // 库存管理接口 - 仅管理员可访问
                .requestMatchers("/api/inventory/**").hasRole("ADMIN")
                
                // 项目管理接口 - 仅管理员可访问新增、更新、删除操作
                .requestMatchers("/api/project/add", "/api/project/update", "/api/project/delete/**").hasRole("ADMIN")
                // 项目列表查询接口 - 所有认证用户可访问
                .requestMatchers("/api/project/list").authenticated()
                
                // 耗材申请接口 - 所有认证用户可访问
                .requestMatchers("/api/application/**").authenticated()
                
                // 其他所有请求都允许访问
                .anyRequest().permitAll()
            )
            .httpBasic(httpBasic -> httpBasic.disable()) // 禁用HTTP基本认证
            .formLogin(formLogin -> formLogin.disable()) // 禁用表单登录
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 添加JWT认证过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}