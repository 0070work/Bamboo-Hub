package com.bamboohub.controller;

import com.bamboohub.service.CaptchaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 验证码控制器
 * 提供验证码生成和验证功能的REST API接口
 *
 * @author bamboohub
 * @since 1.0.0
 */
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

        // 将验证码存入session，用于后续验证
        session.setAttribute("captcha", code);

        // 生成验证码图片
        BufferedImage image = captchaService.generateCaptchaImage(code);

        // 设置响应头
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");

        // 将图片写入响应流
        OutputStream out = response.getOutputStream();
        ImageIO.write(image, "png", out);
        out.flush();
        out.close();
    }
}
