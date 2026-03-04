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
        http
            .authorizeRequests()
                // 允许所有用户访问的路径
                .antMatchers("/api/auth/**", "/api/user/login", "/api/user/register", "/api/user/reset-password", "/api/daily-report/**").permitAll()
                // 管理员专用路径（增删改操作）
                .antMatchers("/api/material/add", "/api/material/update", "/api/material/delete/**", 
                            "/api/supplier/add", "/api/supplier/update", "/api/supplier/delete/**",
                            "/api/user/list", "/api/inventory/**", 
                            "/api/project/add", "/api/project/update", "/api/project/delete/**",
                            "/api/application/list").hasRole("ADMIN")
                // 普通用户和管理员都可以访问的路径（查询操作）
                .antMatchers("/api/material/**", "/api/supplier/**", "/api/project/**", 
                            "/api/dashboard/**", "/api/application/add", "/api/application/my-list").permitAll()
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



