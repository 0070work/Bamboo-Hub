package com.example.material;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MaterialManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(MaterialManagementApplication.class, args);
    }

}