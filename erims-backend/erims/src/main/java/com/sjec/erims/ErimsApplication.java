package com.sjec.erims;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class ErimsApplication {
    public static void main(String[] args) {
        SpringApplication.run(ErimsApplication.class, args);
    }
}
