package com.example.material.controller;

import com.example.material.service.CaptchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.IOException;

@RestController
@RequestMapping("/api/auth")
public class CaptchaController {
    
    @Autowired
    private CaptchaService captchaService;
    
    /**
     * 获取验证码图片
     * @param response HTTP响应
     * @param session HTTP会话
     * @throws IOException IO异常
     */
    @GetMapping("/captcha")
    public void getCaptcha(HttpServletResponse response, HttpSession session) throws IOException {
        // 生成4位数字验证码
        String code = captchaService.generateCode();
        
        // 将验证码存储到Session中，设置5分钟过期
        session.setAttribute("captcha", code);
        session.setMaxInactiveInterval(5 * 60); // 5分钟
        
        // 生成验证码图片
        BufferedImage image = captchaService.generateCaptchaImage(code);
        
        // 设置响应头
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        
        // 输出图片到响应流
        javax.imageio.ImageIO.write(image, "png", response.getOutputStream());
        response.getOutputStream().flush();
    }
}