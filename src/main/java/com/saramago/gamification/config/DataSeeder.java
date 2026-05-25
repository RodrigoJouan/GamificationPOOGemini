package com.saramago.gamification.config;

import com.saramago.gamification.entity.Aluno;
import com.saramago.gamification.entity.Curso;
import com.saramago.gamification.repository.AlunoRepository;
import com.saramago.gamification.repository.CursoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Popula o H2 com dados de demonstração para facilitar testes no Swagger/Postman.
 * Ativo apenas nos perfis 'dev' e 'default'.
 */
@Configuration
@Profile({"dev", "default"})
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AlunoRepository alunoRepo, CursoRepository cursoRepo) {
        return args -> {
            if (alunoRepo.count() == 0) {
                alunoRepo.save(Aluno.builder()
                        .nome("Rodrigo Saramago").email("rodrigo@example.com").build());
                alunoRepo.save(Aluno.builder()
                        .nome("Maria Aluna").email("maria@example.com").build());
            }
            if (cursoRepo.count() == 0) {
                cursoRepo.save(Curso.builder()
                        .titulo("Java Básico").categoria("Programação")
                        .descricao("Sintaxe e fundamentos da linguagem Java")
                        .cargaHoraria(20).premium(false).build());
                cursoRepo.save(Curso.builder()
                        .titulo("Spring Boot").categoria("Programação")
                        .descricao("APIs REST com Spring Boot")
                        .cargaHoraria(40).premium(false).build());
                cursoRepo.save(Curso.builder()
                        .titulo("Arquitetura de Microsserviços").categoria("Arquitetura")
                        .descricao("Curso premium sobre microsserviços")
                        .cargaHoraria(60).premium(true).build());
            }
        };
    }
}
