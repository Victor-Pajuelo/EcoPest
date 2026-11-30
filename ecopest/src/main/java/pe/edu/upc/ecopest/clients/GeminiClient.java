package pe.edu.upc.ecopest.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import pe.edu.upc.ecopest.exceptions.RateLimitExceededException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import pe.edu.upc.ecopest.exceptions.ExternalServiceException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);
    private final RestClient restClient;
    private final String apiKey;
    private final String model;
    private final String fallbackModel;
    private final AiUsageLimiter limiter;

    // Maximos para que una sola peticion no gaste demasiado: texto de 4000 caracteres e imagen de unos 2 MB
    private static final int MAX_PROMPT_CHARS = 4000;
    private static final int MAX_IMAGE_BASE64_CHARS = 3_000_000;

    public GeminiClient(AiUsageLimiter limiter,
                        @Value("${gemini.api-key:}") String apiKey,
                        @Value("${gemini.model:gemini-3.8-flash}") String model,
                        @Value("${gemini.fallback-model:gemini-3.1-flash-lite}") String fallbackModel,
                        @Value("${gemini.base-url:https://generativelanguage.googleapis.com}") String baseUrl) {
        this.apiKey = apiKey;
        this.model = model;
        this.fallbackModel = fallbackModel;
        this.limiter = limiter;
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
        factory.setReadTimeout(Duration.ofSeconds(38));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    public String generate(String systemInstruction, String prompt) {
        return generate(systemInstruction, prompt, null, null);
    }

    private Map<String, Object> callModel(String modelName, Map<String, Object> request) {
        return restClient.post()
                .uri("/v1beta/models/{model}:generateContent", modelName)
                .header("x-goog-api-key", apiKey)
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }

    @SuppressWarnings("unchecked")
    public String generate(String systemInstruction, String prompt, String mimeType, String imageBase64) {
        if (!isConfigured()) {
            throw new ExternalServiceException("AI is not configured: set the GEMINI_API_KEY environment variable");
        }
        if (prompt != null && prompt.length() > MAX_PROMPT_CHARS) {
            throw new IllegalArgumentException("The text is too long (maximum " + MAX_PROMPT_CHARS + " characters)");
        }
        if (imageBase64 != null && imageBase64.length() > MAX_IMAGE_BASE64_CHARS) {
            throw new IllegalArgumentException("The image is too large (maximum 2 MB)");
        }
        limiter.acquire();
        List<Map<String, Object>> requestParts = new ArrayList<>();
        requestParts.add(Map.of("text", prompt));
        if (imageBase64 != null && !imageBase64.isBlank()) {
            requestParts.add(Map.of("inlineData", Map.of("mimeType", mimeType, "data", imageBase64)));
        }
        Map<String, Object> request = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemInstruction))),
                "contents", List.of(Map.of("role", "user", "parts", requestParts)),
                "generationConfig", Map.of("maxOutputTokens", 512));
        try {
            Map<String, Object> body;
            try {
                body = callModel(model, request);
            } catch (HttpServerErrorException | HttpClientErrorException.TooManyRequests | ResourceAccessException e) {
                boolean hasFallback = fallbackModel != null && !fallbackModel.isBlank()
                        && !fallbackModel.equals(model);
                if (!hasFallback && e instanceof HttpClientErrorException.TooManyRequests) {
                    throw e;
                }
                String retryModel = hasFallback ? fallbackModel : model;
                log.warn("Gemini principal: {}. Se reintentará una vez{}.", failureReason(e),
                        hasFallback ? " con el modelo de respaldo" : "");
                waitBeforeRetry();
                limiter.acquire();
                body = callModel(retryModel, request);
            }
            List<Map<String, Object>> candidates = body == null ? null : (List<Map<String, Object>>) body.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new ExternalServiceException("The AI service returned no answer");
            }
            Map<String, Object> candidate = candidates.get(0);
            Object finishReason = candidate.get("finishReason");
            if (finishReason != null && !"STOP".equals(finishReason)) {
                throw new ExternalServiceException("The AI answer was incomplete or blocked; no recommendation was saved");
            }
            Map<String, Object> content = (Map<String, Object>) candidate.get("content");
            List<Map<String, Object>> parts = content == null ? null : (List<Map<String, Object>>) content.get("parts");
            if (parts == null || parts.isEmpty()) {
                throw new ExternalServiceException("The AI service returned an empty answer");
            }
            StringBuilder answer = new StringBuilder();
            for (Map<String, Object> part : parts) {
                if (!Boolean.TRUE.equals(part.get("thought")) && part.get("text") instanceof String text) {
                    answer.append(text);
                }
            }
            if (answer.toString().isBlank()) {
                throw new ExternalServiceException("The AI service returned an empty answer");
            }
            return answer.toString().trim();
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.warn("Gemini devolvió HTTP 429");
            throw new RateLimitExceededException("Se alcanzó la cuota de Gemini. Intente más tarde.");
        } catch (ExternalServiceException | RateLimitExceededException e) {
            throw e;
        } catch (ResourceAccessException | RestClientResponseException e) {
            log.warn("Gemini: {}", failureReason(e));
            throw new ExternalServiceException("Gemini no está disponible en este momento.");
        } catch (RuntimeException e) {
            log.warn("Formato de respuesta de Gemini: {}", e.getClass().getSimpleName());
            throw new ExternalServiceException("Gemini devolvió una respuesta que no se pudo procesar.");
        }
    }
    private String failureReason(RuntimeException error) {
        return error instanceof RestClientResponseException response
                ? "HTTP " + response.getStatusCode().value()
                : error.getClass().getSimpleName() + "/" +
                        (error.getCause() == null ? "sin causa" : error.getCause().getClass().getSimpleName());
    }

    private void waitBeforeRetry() {
        try {
            Thread.sleep(8000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExternalServiceException("La consulta a Gemini fue interrumpida.");
        }
    }
}
