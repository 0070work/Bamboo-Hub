package com.bamboohub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BambooHubApplication {

    public static void main(String[] args) {
        // DJL将自动下载PyTorch库
        System.out.println("DJL配置: 启用自动下载PyTorch库");
        
        SpringApplication.run(BambooHubApplication.class, args);
    }

}
