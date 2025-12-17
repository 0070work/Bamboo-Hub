package com.example.material.config;

import com.example.material.entity.User;
import com.example.material.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private UserService userService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // 从请求头中获取Authorization
        String authorizationHeader = request.getHeader("Authorization");
        
        // 检查是否有Authorization头且格式正确
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            try {
                // 提取用户ID
                String userIdStr = authorizationHeader.substring(7); // 去掉"Bearer "前缀
                Long userId = Long.parseLong(userIdStr);
                
                // 根据用户ID查找用户
                User user = userService.getById(userId);
                
                if (user != null) {
                    // 创建认证对象
                    // 注意：Spring Security默认会在角色名称前加上"ROLE_"前缀
                    String roleName = user.getRole();
                    if (!roleName.startsWith("ROLE_")) {
                        roleName = "ROLE_" + roleName.toUpperCase();
                    }
                    
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            user.getUsername(), 
                            null, 
                            Collections.singletonList(new SimpleGrantedAuthority(roleName))
                    );
                    
                    // 将认证信息设置到安全上下文中
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (Exception e) {
                logger.error("无法设置用户认证: ", e);
            }
        }
        
        // 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
}