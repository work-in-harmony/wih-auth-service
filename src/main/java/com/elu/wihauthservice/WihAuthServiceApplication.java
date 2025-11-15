package com.elu.wihauthservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class WihAuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WihAuthServiceApplication.class, args);
    }

}
