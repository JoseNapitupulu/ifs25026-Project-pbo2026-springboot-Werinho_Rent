package org.delcom.werinho_rent;

import com.sun.net.httpserver.HttpServer;
import org.delcom.werinho_rent.adapter.ai.OpenAiTangkapanService;
import org.delcom.werinho_rent.domain.entity.AiGeneratedTangkapan;
import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiTangkapanServiceTest {

    private HttpServer server;
    private final AtomicInteger statusCode = new AtomicInteger(200);
    private final AtomicReference<String> responseBody = new AtomicReference<>("");
    private String baseUrl;

    @BeforeEach
    void setUp() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            byte[] bytes = responseBody.get().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode.get(), bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/v1";
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void validatesConfigAndPrompt() {
        var service = new OpenAiTangkapanService(baseUrl, "secret", "model");
        assertThrows(ValidationException.class, () -> service.generateTangkapan(null));
        assertThrows(ValidationException.class, () -> service.generateTangkapan(" "));

        assertThrows(ValidationException.class, () ->
                new OpenAiTangkapanService(null, "secret", "model").generateTangkapan("cerita"));
        assertThrows(ValidationException.class, () ->
                new OpenAiTangkapanService(" ", "secret", "model").generateTangkapan("cerita"));
        assertThrows(ValidationException.class, () ->
                new OpenAiTangkapanService(baseUrl, null, "model").generateTangkapan("cerita"));
        assertThrows(ValidationException.class, () ->
                new OpenAiTangkapanService(baseUrl, " ", "model").generateTangkapan("cerita"));
        assertThrows(ValidationException.class, () ->
                new OpenAiTangkapanService(baseUrl, "key", "model").generateTangkapan("cerita"));
    }

    @Test
    void parsesJsonArrayMarkdownAndMetodeAliases() throws Exception {
        responseBody.set("""
                {
                  "choices": [{
                    "message": {
                      "content": "```json\\n[{\\"jenisIkan\\":\\"Mujair\\",\\"beratGram\\":300,\\"metode\\":\\"mancing\\",\\"lokasi\\":\\"Balige\\"},{\\"jenisIkan\\":\\"Nila\\",\\"beratGram\\":600,\\"metode\\":\\"jala\\",\\"lokasi\\":\\"Porsea\\"},{\\"jenisIkan\\":\\"Pora-pora\\",\\"beratGram\\":500,\\"metode\\":\\"bubu\\",\\"lokasi\\":\\"Lumban Silintong\\"},{\\"jenisIkan\\":\\"Unknown\\",\\"beratGram\\":200,\\"metode\\":\\"tombak\\",\\"lokasi\\":\\"Toba\\"},{\\"jenisIkan\\":\\"NullMetode\\",\\"beratGram\\":100,\\"lokasi\\":\\"Toba\\"}]\\n```"
                    }
                  }]
                }
                """);

        var service = new OpenAiTangkapanService(baseUrl + "/", "secret", null);
        List<AiGeneratedTangkapan> items = service.generateTangkapan("cerita mancing");
        assertEquals(5, items.size());
        assertEquals(MetodeTangkap.PANCING, items.get(0).metode());
        assertEquals(MetodeTangkap.JARING, items.get(1).metode());
        assertEquals(MetodeTangkap.BUBU, items.get(2).metode());
        assertNull(items.get(3).metode());
        assertNull(items.get(4).metode());
    }

    @Test
    void parsesSingleObjectAndReasoningContentFallbackAndFullEndpoint() throws Exception {
        responseBody.set("""
                {
                  "choices": [{
                    "message": {
                      "content": "",
                      "reasoning_content": "{\\"jenisIkan\\":\\"Ikan Mas\\",\\"beratGram\\":950,\\"metode\\":\\"PANCING\\",\\"lokasi\\":\\"Balige\\"}"
                    }
                  }]
                }
                """);

        var service = new OpenAiTangkapanService(baseUrl + "/chat/completions", "secret", "model");
        List<AiGeneratedTangkapan> items = service.generateTangkapan("dapat ikan mas");
        assertEquals(1, items.size());
        assertEquals("Ikan Mas", items.get(0).jenisIkan());
        assertEquals(950L, items.get(0).beratGram());
    }

    @Test
    void handlesHttpErrorsAndMalformedResponses() {
        var service = new OpenAiTangkapanService(baseUrl, "secret", "model");

        statusCode.set(401);
        responseBody.set("unauthorized");
        assertTrue(assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"))
                .getMessage().contains("401"));

        statusCode.set(403);
        responseBody.set("forbidden");
        assertTrue(assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"))
                .getMessage().contains("403"));

        statusCode.set(500);
        responseBody.set("");
        assertTrue(assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"))
                .getMessage().contains("500"));

        statusCode.set(200);
        responseBody.set("{\"choices\":[{\"message\":{\"content\":\"\"}}]}");
        assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"));

        responseBody.set("{\"choices\":[{\"message\":{\"content\":\"tidak ada json\"}}]}");
        assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"));

        responseBody.set("{\"choices\":[{\"message\":{\"content\":\"[hanya buka\"}}]}");
        assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"));

        responseBody.set("{\"choices\":[{\"message\":{\"content\":\"{hanya buka\"}}]}");
        assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"));

        responseBody.set("{\"choices\":[{\"message\":{\"content\":\"[invalid json]\"}}]}");
        assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"));

        var unreachable = new OpenAiTangkapanService("http://127.0.0.1:1/v1", "secret", "model");
        assertThrows(DomainException.class, () -> unreachable.generateTangkapan("cerita"));

        Thread.currentThread().interrupt();
        try {
            assertThrows(DomainException.class, () -> service.generateTangkapan("cerita"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
