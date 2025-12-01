package com.example.bajaj;

import com.example.bajaj.service.QualifierService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BajajQualifierApplication {

    public static void main(String[] args) {
        SpringApplication.run(BajajQualifierApplication.class, args);
    }

    @Bean
    CommandLineRunner run(QualifierService service) {
        // Run on startup (no controllers triggering the flow) — per PDF requirements.
        return args -> service.execute();
    }
}
