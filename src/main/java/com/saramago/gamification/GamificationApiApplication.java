package com.saramago.gamification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação.
 * Inicializa o contexto Spring Boot e expõe a API REST de Gamificação.
 *
 * @author Rodrigo Saramago
 */
@SpringBootApplication
public class GamificationApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GamificationApiApplication.class, args);
    }
}
