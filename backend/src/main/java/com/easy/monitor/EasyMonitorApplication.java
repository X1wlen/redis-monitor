package com.easy.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EasyMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(EasyMonitorApplication.class, args);
    }

}