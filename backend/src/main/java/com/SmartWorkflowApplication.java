package com.smartworkflow;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class SmartWorkflowApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartWorkflowApplication.class, args);
    }
}