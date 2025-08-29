package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;          // <-- Add this
import org.springframework.boot.CommandLineRunner;
@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}
	
 @Bean
    CommandLineRunner testRunner() {
        return args -> System.out.println("Forced runner executed");
    }
}
