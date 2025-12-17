package com.example.material.service;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

@Service
public class CaptchaService {
    
    /**
     * 生成4位数字验证码
     * @return 4位数字字符串
     */
    public String generateCode() {
        Random random = new Random();
        // 生成4位数字验证码 (1000-9999)
        return String.valueOf(1000 + random.nextInt(9000));
    }
    
    /**
     * 生成验证码图片
     * @param code 验证码
     * @return BufferedImage 验证码图片
     */
    public BufferedImage generateCaptchaImage(String code) {
        // 图片宽度和高度
        int width = 120;
        int height = 40;
        
        // 创建图片
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        
        // 设置背景色为白色
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        
        // 绘制边框
        g.setColor(Color.LIGHT_GRAY);
        g.drawRect(0, 0, width - 1, height - 1);
        
        // 设置字体
        g.setFont(new Font("Arial", Font.BOLD, 24));
        
        // 绘制数字验证码
        g.setColor(Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        int x = (width - fm.stringWidth(code)) / 2;
        int y = (height - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(code, x, y);
        
        // 添加干扰元素
        Random random = new Random();
        
        // 添加干扰线
        g.setColor(Color.GRAY);
        for (int i = 0; i < 3; i++) {
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            g.drawLine(x1, y1, x2, y2);
        }
        
        // 添加干扰点
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < 20; i++) {
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            g.drawOval(x1, y1, 1, 1);
        }
        
        g.dispose();
        return image;
    }
    
    /**
     * 将BufferedImage转换为Base64编码的PNG图片数据
     * @param image 图片
     * @return Base64编码的图片数据
     * @throws IOException IO异常
     */
    public String encodeToString(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "png", baos);
        byte[] bytes = baos.toByteArray();
        return Base64.getEncoder().encodeToString(bytes);
    }
}