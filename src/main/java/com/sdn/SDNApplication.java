package com.sdn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SDNApplication {
    public static void main(String[] args) {
        SpringApplication.run(SDNApplication.class, args);
    }
}
