
package com.example.airesumepro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class AiresumeproApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiresumeproApplication.class, args);
    }

    // This is the CRITICAL fix. It creates the "Messenger"
    // that GeminiService needs to talk to Google.
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}