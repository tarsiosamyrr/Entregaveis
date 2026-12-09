package com.curso.lojavirtual;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class LojaVirtualApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(LojaVirtualApiApplication.class, args);
    }
}
