package org.delcom.werinho_rent.adapter.ai;

import org.delcom.werinho_rent.domain.entity.AiGeneratedTangkapan;
import org.delcom.werinho_rent.domain.entity.MetodeTangkap;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.ITangkapanAiService;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter HTTP ke API OpenAI-compatible (OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL)
 * untuk mengubah cerita pemancing Danau Toba menjadi daftar catatan tangkapan terstruktur.
 */
public class OpenAiTangkapanService implements ITangkapanAiService {

    private static final String SYSTEM_PROMPT = """
            Anda adalah asisten logbook memancing Danau Toba (DengkeLog).
            Tugas Anda: baca cerita bebas pemancing dan ekstrak setiap catatan tangkapan ikan.
            Balas HANYA dengan JSON array valid tanpa teks tambahan atau penjelasan, dengan format:
            [{"jenisIkan": string, "beratGram": number, "metode": "PANCING"|"JARING"|"BUBU", "lokasi": string}]
            Aturan ekstraksi:
            1. Jika pemancing menyebut beberapa ekor ikan (misal "dua ikan mujair sekitar 300 gram"),
               buat entri terpisah untuk setiap ekor jika beratnya per ekor, atau estimasi wajar per catatan.
            2. Konversi semua satuan berat ke bilangan bulat gram (misal setengah kilo = 500, hampir sekilo = 950, 1.2 kg = 1200).
            3. Gunakan metode HANYA salah satu dari: "PANCING", "JARING", atau "BUBU".
            4. Isi lokasi sesuai nama tempat di cerita (misal "Dermaga Balige", "Lumban Silintong", "Danau Toba").
            """;

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public OpenAiTangkapanService(String endpoint, String apiKey, String model) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public List<AiGeneratedTangkapan> generateTangkapan(String prompt) throws DomainException {
        String content = callChatCompletion(prompt);
        return parseItems(content);
    }

    private String callChatCompletion(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Cerita memancing wajib diisi.");
        }
        if (endpoint == null || endpoint.isBlank()) {
            throw new ValidationException("Konfigurasi OPENAI_ENDPOINT belum diatur.");
        }
        if (apiKey == null || apiKey.isBlank() || "key".equalsIgnoreCase(apiKey.trim())) {
            throw new ValidationException("Konfigurasi OPENAI_KEY belum diatur dengan benar.");
        }
        try {
            ObjectNode body = objectMapper.createObjectNode();
            body.put("model", model == null ? "" : model.trim());
            ArrayNode messages = body.putArray("messages");
            messages.add(objectMapper.createObjectNode()
                    .put("role", "system").put("content", SYSTEM_PROMPT));
            messages.add(objectMapper.createObjectNode()
                    .put("role", "user").put("content", prompt));
            body.put("temperature", 0.3);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(resolveUrl()))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "Bearer " + apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status != 200) {
                String bodyText = response.body();
                String detail = bodyText.isBlank() ? "(badan respons kosong)" : bodyText;
                if (status == 401 || status == 403) {
                    throw new DomainException("Layanan AI menolak kredensial (" + status
                            + "). Periksa OPENAI_KEY/OPENAI_ENDPOINT. Respons: " + detail);
                }
                throw new DomainException("Layanan AI mengembalikan error (" + status
                        + "). Respons: " + detail);
            }
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode messageNode = root.path("choices").path(0).path("message");
            String content = messageNode.path("content").asText("");
            if (content.isBlank()) {
                content = messageNode.path("reasoning_content").asText("");
            }
            return content;
        } catch (DomainException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Pemanggilan layanan AI terhenti: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new DomainException("Gagal memanggil layanan AI: " + e.getMessage(), e);
        }
    }

    private String resolveUrl() {
        String base = endpoint.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.endsWith("/chat/completions")) {
            return base;
        }
        return base + "/chat/completions";
    }

    private List<AiGeneratedTangkapan> parseItems(String content) throws DomainException {
        String json = extractJsonArray(content);
        try {
            JsonNode array = objectMapper.readTree(json);
            List<AiGeneratedTangkapan> items = new ArrayList<>();
            for (JsonNode node : array) {
                items.add(new AiGeneratedTangkapan(
                        node.path("jenisIkan").asText(null),
                        node.path("beratGram").asLong(0),
                        parseMetode(node.path("metode").asText(null)),
                        node.path("lokasi").asText(null)));
            }
            return items;
        } catch (Exception e) {
            throw new DomainException("Gagal membaca respons AI: " + e.getMessage(), e);
        }
    }

    private String extractJsonArray(String content) throws DomainException {
        if (content.isBlank()) {
            throw new DomainException("Respons AI kosong.");
        }
        String cleaned = content.replace("```json", "").replace("```", "").trim();
        int start = cleaned.indexOf('[');
        int end = cleaned.lastIndexOf(']');
        if (start >= 0 && end >= start) {
            return cleaned.substring(start, end + 1);
        }
        int objStart = cleaned.indexOf('{');
        int objEnd = cleaned.lastIndexOf('}');
        if (objStart >= 0 && objEnd >= objStart) {
            return "[" + cleaned.substring(objStart, objEnd + 1) + "]";
        }
        throw new DomainException("Respons AI tidak memuat array JSON.");
    }

    private MetodeTangkap parseMetode(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        return switch (value) {
            case "PANCING", "MEMANCING", "MANCING", "JORAN" -> MetodeTangkap.PANCING;
            case "JARING", "JALA", "MENJARING" -> MetodeTangkap.JARING;
            case "BUBU", "PERANGKAP" -> MetodeTangkap.BUBU;
            default -> null;
        };
    }
}
