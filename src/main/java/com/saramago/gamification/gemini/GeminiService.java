package com.saramago.gamification.gemini;

import com.saramago.gamification.dto.RecomendacaoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

/**
 * TAREFA BÔNUS - Integração com Google Gemini LLM.
 * Recebe o interesse do aluno e devolve uma trilha de aprendizagem sugerida.
 *
 * Configure as propriedades:
 *   gemini.api-key   (ou variável de ambiente GEMINI_API_KEY)
 *   gemini.model     (default: gemini-2.5-flash)
 *
 * Documentação oficial:
 *   https://ai.google.dev/gemini-api/docs/models
 */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);
    private static final String GEMINI_BASE_URL =
        "https://generativelanguage.googleapis.com/v1beta/models";

    private final WebClient webClient;

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.5-flash}")
    private String modelo;

    public GeminiService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public RecomendacaoDTO.Response gerarTrilha(RecomendacaoDTO.Request request) {
        // Sem chave: usa fallback offline (não quebra a aplicação)
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("GEMINI_API_KEY não configurada — usando fallback offline.");
            return RecomendacaoDTO.Response.builder()
                    .interesse(request.getInteresse())
                    .modelo("offline-fallback (sem API key)")
                    .trilhaSugerida(trilhaOffline(request))
                    .build();
        }

        String url = GEMINI_BASE_URL + "/" + modelo + ":generateContent?key=" + apiKey;
        String prompt = String.format(
            "Como tutor de uma plataforma EAD, sugira uma trilha de aprendizagem " +
            "com 5 cursos para um aluno de nível %s interessado em '%s'. " +
            "Retorne em formato de lista numerada curta, em português.",
            request.getNivel() == null ? "iniciante" : request.getNivel(),
            request.getInteresse());

        Map<String, Object> body = Map.of(
            "contents", List.of(Map.of(
                "parts", List.of(Map.of("text", prompt))
            ))
        );

        log.info("Chamando Gemini API: modelo={}, interesse={}", modelo, request.getInteresse());

        try {
            Map<?, ?> response = webClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String texto = extrairTexto(response);
            log.info("Resposta Gemini recebida com sucesso ({} chars)", texto.length());

            return RecomendacaoDTO.Response.builder()
                    .interesse(request.getInteresse())
                    .modelo(modelo)
                    .trilhaSugerida(texto)
                    .build();

        } catch (WebClientResponseException e) {
            // Erro HTTP do Gemini (404, 401, 429, etc.) - log detalhado
            String detalhe = String.format("HTTP %d %s - %s",
                    e.getStatusCode().value(),
                    e.getStatusText(),
                    interpretarErro(e));
            log.error("Erro ao chamar Gemini: {} | Body: {}", detalhe, e.getResponseBodyAsString());

            return RecomendacaoDTO.Response.builder()
                    .interesse(request.getInteresse())
                    .modelo("erro: " + detalhe)
                    .trilhaSugerida(trilhaOffline(request))
                    .build();

        } catch (Exception e) {
            log.error("Erro inesperado ao chamar Gemini", e);
            return RecomendacaoDTO.Response.builder()
                    .interesse(request.getInteresse())
                    .modelo("erro: " + e.getClass().getSimpleName() + " - " + e.getMessage())
                    .trilhaSugerida(trilhaOffline(request))
                    .build();
        }
    }

    /**
     * Traduz status codes do Gemini em mensagens humanas.
     */
    private String interpretarErro(WebClientResponseException e) {
        return switch (e.getStatusCode().value()) {
            case 400 -> "Requisição inválida. Verifique o nome do modelo em application.properties.";
            case 401, 403 -> "API key inválida ou sem permissão. Gere uma nova em https://aistudio.google.com/app/apikey";
            case 404 -> "Modelo '" + modelo + "' não encontrado/descontinuado. Use 'gemini-2.5-flash'.";
            case 429 -> "Limite de requisições excedido. Tente novamente em alguns segundos.";
            case 500, 503 -> "Servidor Gemini indisponível. Tente mais tarde.";
            default -> "Erro " + e.getStatusCode();
        };
    }

    @SuppressWarnings("unchecked")
    private String extrairTexto(Map<?, ?> response) {
        if (response == null) return "Sem resposta do modelo.";
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
        if (candidates == null || candidates.isEmpty()) return "Sem resposta do modelo.";
        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        if (content == null) return "Sem conteúdo.";
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        if (parts == null || parts.isEmpty()) return "Sem partes.";
        return String.valueOf(parts.get(0).get("text"));
    }

    private String trilhaOffline(RecomendacaoDTO.Request request) {
        return "Trilha sugerida para '" + request.getInteresse() + "':\n" +
               "1. Fundamentos\n2. Conceitos Intermediários\n3. Prática Guiada\n" +
               "4. Projeto Real\n5. Estudo de Caso Avançado";
    }
}
