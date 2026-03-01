package com.bamboohub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BambooHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(BambooHubApplication.class, args);
    }

}
