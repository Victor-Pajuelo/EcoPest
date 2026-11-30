package pe.edu.upc.ecopest.clients;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.upc.ecopest.exceptions.ExternalServiceException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class GeminiClientTest {
    private HttpServer server;
    private String response;
    private boolean primaryUnavailable;
    private AtomicInteger calls;
    private GeminiClient client;

    @BeforeEach
    void setup() throws Exception {
        calls = new AtomicInteger();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1beta/models/", exchange -> {
            calls.incrementAndGet();
            exchange.getRequestBody().readAllBytes();
            boolean unavailable = primaryUnavailable && exchange.getRequestURI().getPath().contains("/primary:");
            byte[] body = (unavailable ? "{}" : response).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(unavailable ? 503 : 200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        client = new GeminiClient(new AiUsageLimiter(20, 100), "test-only-key", "primary", "fallback",
                "http://127.0.0.1:" + server.getAddress().getPort());
    }

    @AfterEach
    void cleanup() { server.stop(0); }

    @Test
    void joinsAnswerPartsWithoutExposingThoughtParts() {
        response = "{\"candidates\":[{\"finishReason\":\"STOP\",\"content\":{\"parts\":[{\"thought\":true,\"text\":\"internal\"},{\"text\":\"Primero limpiar. \"},{\"text\":\"Despues revisar.\"}]}}]}";
        assertEquals("Primero limpiar. Despues revisar.", client.generate("Sistema", "Incidente"));
    }

    @Test
    void rejectsWhitespaceAnswers() {
        response = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"   \"}]}}]}";
        assertThrows(ExternalServiceException.class, () -> client.generate("Sistema", "Incidente"));
    }

    @Test
    void rejectsCutOffAnswers() {
        response = "{\"candidates\":[{\"finishReason\":\"MAX_TOKENS\",\"content\":{\"parts\":[{\"text\":\"Texto incompleto\"}]}}]}";
        assertThrows(ExternalServiceException.class, () -> client.generate("Sistema", "Incidente"));
    }

    @Test
    void rejectsMissingCandidates() {
        response = "{\"candidates\":[]}";
        assertThrows(ExternalServiceException.class, () -> client.generate("Sistema", "Incidente"));
    }

    @Test
    void usesFallbackWhenPrimaryIsUnavailable() {
        primaryUnavailable = true;
        response = "{\"candidates\":[{\"finishReason\":\"STOP\",\"content\":{\"parts\":[{\"text\":\"Respuesta de respaldo\"}]}}]}";
        assertEquals("Respuesta de respaldo", client.generate("Sistema", "Incidente"));
        assertEquals(2, calls.get());
    }
}
