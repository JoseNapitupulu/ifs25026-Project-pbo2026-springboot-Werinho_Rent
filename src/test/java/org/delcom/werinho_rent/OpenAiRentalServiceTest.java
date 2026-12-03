package org.delcom.werinho_rent;

import com.sun.net.httpserver.HttpServer;
import org.delcom.werinho_rent.adapter.ai.OpenAiRentalService;
import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiRentalServiceTest {

    private HttpServer server;
    private int port;
    private volatile String lastAuthHeader;
    private volatile int status = 200;
    private volatile String responseBody = "{}";

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/v1/chat/completions", exchange -> {
            lastAuthHeader = exchange.getRequestHeaders().getFirst("Authorization");
            byte[] out = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, out.length == 0 ? -1 : out.length);
            if (out.length > 0) {
                exchange.getResponseBody().write(out);
            }
            exchange.close();
        });
        server.start();
        port = server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private String baseUrl() {
        return "http://localhost:" + port + "/api/v1";
    }

    @Test
    void sendsBearerTokenAndParsesRecommendations() throws Exception {
        responseBody = "{\"choices\":[{\"message\":{\"content\":"
                + "\"[{\\\"vehicleName\\\":\\\"Sepeda Gunung\\\",\\\"vehicleType\\\":\\\"BICYCLE\\\","
                + "\\\"durationDays\\\":2,\\\"estimatedTotalPrice\\\":100000,\\\"notes\\\":\\\"ok\\\"}]\"}}]}";

        OpenAiRentalService service = new OpenAiRentalService(baseUrl(), "mykey", "model-x");
        List<AiGeneratedRental> items = service.generateRentals("prompt");

        assertEquals(1, items.size());
        AiGeneratedRental first = items.get(0);
        assertEquals("Sepeda Gunung", first.vehicleName());
        assertEquals(VehicleType.BICYCLE, first.vehicleType());
        assertEquals(2, first.durationDays());
        assertEquals(100_000L, first.estimatedTotalPrice());
        assertEquals("Bearer mykey", lastAuthHeader);
    }

    @Test
    void throwsClearErrorOnUnauthorized() {
        status = 401;
        responseBody = "";
        OpenAiRentalService service = new OpenAiRentalService(baseUrl(), "mykey", "model-x");
        DomainException ex = assertThrows(DomainException.class, () -> service.generateRentals("prompt"));
        assertTrue(ex.getMessage().contains("401"));
        assertTrue(ex.getMessage().contains("OPENAI_KEY"));
    }

    @Test
    void rejectsPlaceholderKey() {
        OpenAiRentalService service = new OpenAiRentalService(baseUrl(), "key", "model-x");
        assertThrows(ValidationException.class, () -> service.generateRentals("prompt"));
    }

    @Test
    void rejectsBlankPrompt() {
        OpenAiRentalService service = new OpenAiRentalService(baseUrl(), "mykey", "model-x");
        assertThrows(ValidationException.class, () -> service.generateRentals("  "));
    }
}
