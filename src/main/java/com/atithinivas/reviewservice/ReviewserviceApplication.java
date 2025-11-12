package com.atithinivas.reviewservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.atithinivas.reviewservice.client")
public class ReviewserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReviewserviceApplication.class, args);
    }
}