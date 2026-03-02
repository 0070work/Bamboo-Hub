package com.bamboohub.config;

import com.bamboohub.entity.User;
import com.bamboohub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private UserService userService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        
        // 从请求头中获取Authorization
        String authorizationHeader = request.getHeader("Authorization");
        
        // 检查是否有Authorization头且格式正确
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            try {
                // 提取用户ID
                // 去掉"Bearer "前缀
                String userIdStr = authorizationHeader.substring(7);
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



