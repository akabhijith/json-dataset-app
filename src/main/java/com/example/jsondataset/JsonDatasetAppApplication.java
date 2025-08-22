package com.example.jsondataset;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JsonDatasetAppApplication {

	public static void main(String[] args) {
        System.out.println("🚀 Application started successfully!");
        System.out.println("📍 Access at: http://localhost:8080");
        System.out.println("💾 H2 Console: http://localhost:8080/h2-console");

        SpringApplication.run(JsonDatasetAppApplication.class, args);
	}

}
