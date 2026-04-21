package com.bamboohub.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeRequests()
                // 允许所有用户访问的路径（无需认证）
                .antMatchers("/api/auth/**", "/api/user/login", "/api/user/register", "/api/user/reset-password").permitAll()
                // 库存查询（列表、详情、统计）允许所有已认证用户访问
                .antMatchers("/api/inventory/list", "/api/inventory/statistics", "/api/inventory/{id}").authenticated()
                // 普通用户和管理员都可以访问的路径（查询操作）
                .antMatchers("/api/material/**", "/api/supplier/**", "/api/project/**", 
                            "/api/dashboard/**", "/api/application/add", "/api/application/my-list").authenticated()
                // LSTM模型预测接口允许所有已认证用户访问
                .antMatchers("/api/lstm/predict/**", "/api/lstm/predict-all", "/api/lstm/metrics", "/api/lstm/status").authenticated()
                // LSTM模型训练接口（开发阶段暂时放行，生产环境应限制为admin）
                .antMatchers("/api/lstm/train").permitAll()
                // 周报查询允许所有已认证用户访问
                .antMatchers("/api/daily-report/**").authenticated()
                // 管理员专用路径（增删改操作）
                .antMatchers("/api/material/add", "/api/material/update", "/api/material/delete/**",
                            "/api/supplier/add", "/api/supplier/update", "/api/supplier/delete/**",
                            "/api/user/list",
                            "/api/project/add", "/api/project/update", "/api/project/delete/**",
                            "/api/application/list").hasRole("ADMIN")
                // 库存管理操作（增删改）仅限管理员
                .antMatchers("/api/inventory/add", "/api/inventory/update", "/api/inventory/delete/**").hasRole("ADMIN")
                // 其他路径需要认证
                .anyRequest().authenticated()
            .and()
            // 添加 JWT 认证过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // 禁用 HTTP 基本认证
            .httpBasic().disable()
            // 禁用表单登录
            .formLogin().disable()
            .csrf().disable();

        return http.build();
    }
}



