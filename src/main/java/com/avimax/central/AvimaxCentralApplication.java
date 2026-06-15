package com.avimax.central;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AvimaxCentralApplication {
    public static void main(String[] args) {
        SpringApplication.run(AvimaxCentralApplication.class, args);
    }
}
