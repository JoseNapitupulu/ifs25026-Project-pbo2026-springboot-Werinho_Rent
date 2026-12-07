package org.delcom.werinho_rent.adapter.ai;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.delcom.werinho_rent.domain.entity.AiGeneratedRental;
import org.delcom.werinho_rent.domain.entity.VehicleType;
import org.delcom.werinho_rent.domain.exception.DomainException;
import org.delcom.werinho_rent.domain.exception.ValidationException;
import org.delcom.werinho_rent.domain.repository.IRentalAiService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter HTTP ke API OpenAI-compatible (OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL).
 */
public class OpenAiRentalService implements IRentalAiService {

    private static final String SYSTEM_PROMPT = """
            Anda adalah asisten rental kendaraan. Berdasarkan katalog kendaraan yang tersedia
            dan permintaan penyewa, hasilkan rekomendasi penyewaan. Balas HANYA dengan JSON array
            tanpa penjelasan, dengan setiap elemen berformat:
            {"vehicleName": string, "vehicleType": "BICYCLE"|"MOTORCYCLE"|"CAR",
             "startDate": "YYYY-MM-DD", "durationDays": number,
             "estimatedTotalPrice": number, "notes": string}
            """;

    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public OpenAiRentalService(String endpoint, String apiKey, String model) {
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public List<AiGeneratedRental> generateRentals(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) {
            throw new ValidationException("Prompt AI wajib diisi.");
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
            body.put("temperature", 0.7);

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
                String detail = response.body() == null || response.body().isBlank()
                        ? "(badan respons kosong)" : response.body();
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
            return parseItems(content);
        } catch (DomainException e) {
            throw e;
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

    private List<AiGeneratedRental> parseItems(String content) throws DomainException {
        String json = extractJsonArray(content);
        try {
            JsonNode array = objectMapper.readTree(json);
            if (!array.isArray()) {
                throw new DomainException("Respons AI bukan berupa array JSON.");
            }
            List<AiGeneratedRental> items = new ArrayList<>();
            for (JsonNode node : array) {
                items.add(new AiGeneratedRental(
                        node.path("vehicleName").asText(null),
                        parseType(node.path("vehicleType").asText(null)),
                        parseDate(node.path("startDate").asText(null)),
                        node.path("durationDays").asInt(1),
                        node.path("estimatedTotalPrice").asLong(0),
                        node.path("notes").asText(null)));
            }
            return items;
        } catch (DomainException e) {
            throw e;
        } catch (Exception e) {
            throw new DomainException("Gagal membaca respons AI: " + e.getMessage(), e);
        }
    }

    private String extractJsonArray(String content) throws DomainException {
        if (content == null || content.isBlank()) {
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

    private VehicleType parseType(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        return switch (value) {
            case "BICYCLE", "SEPEDA", "BIKE" -> VehicleType.BICYCLE;
            case "MOTORCYCLE", "MOTOR", "MOTORBIKE" -> VehicleType.MOTORCYCLE;
            case "CAR", "MOBIL", "AUTO" -> VehicleType.CAR;
            default -> null;
        };
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
