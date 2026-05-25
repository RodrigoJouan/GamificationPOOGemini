package com.saramago.gamification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Gamification API – Educação Continuada")
                .description("API REST construída em Spring Boot seguindo Clean Architecture, " +
                             "TDD, BDD e ATDD. Projeto da disciplina de POO.")
                .version("1.0.0")
                .contact(new Contact()
                        .name("Rodrigo Saramago")
                        .email("rodrigo.saramago@example.com"))
                .license(new License().name("MIT")));
    }
}
