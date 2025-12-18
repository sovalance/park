package com.amusement.park;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
        System.out.println("🎢 Backend запущен на http://localhost:8085");
        System.out.println("📚 Swagger UI: http://localhost:8085/swagger-ui.html");
    }
}