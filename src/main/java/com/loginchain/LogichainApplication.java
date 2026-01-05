package com.logichain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LogichainApplication {
    public static void main(String[] args) {
        SpringApplication.run(LogichainApplication.class, args);
        System.out.println("=== LogiChain SCM System Started Successfully ===");
        System.out.println("=== API available at: http://localhost:8080 ===");
    }
}