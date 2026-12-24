package com.example.reframe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@EnableJpaAuditing
@RestController
@RequestMapping("/api")
public class ReframeApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReframeApplication.class, args);
	}

	@GetMapping("/health")
	public String healthCheck() {
		return "Reframe backend is running!";
	}
}
