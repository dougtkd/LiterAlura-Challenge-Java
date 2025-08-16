package br.com.literalura.literalura.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
public class GutendexClient {

    private static final String BASE = "https://gutendex.com/books/";
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    /** GET simples que retorna JSON já como JsonNode */
    private JsonNode get(String pathOrUrl) throws IOException, InterruptedException {
        String url = pathOrUrl.startsWith("http") ? pathOrUrl : BASE + pathOrUrl;

        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/json")
                .header("User-Agent", "literalura/1.0")
                .GET()
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() / 100 != 2) {
            throw new IOException("HTTP " + resp.statusCode() + " → " + resp.body());
        }
        return mapper.readTree(resp.body());
    }

    /** Pesquisa básica: apenas pelo termo (usa o parâmetro ?search=) */
    public JsonNode search(String query) throws IOException, InterruptedException {
        String q = query == null ? "" : URLEncoder.encode(query, StandardCharsets.UTF_8);
        return get("?search=" + q);
    }

    /**
     * Pesquisa com idioma preferido e tamanho de página.
     * Ex.: search("Dom Casmurro", "pt", 1)
     */
    public JsonNode search(String query, String preferredLang, int pageSize)
            throws IOException, InterruptedException {

        List<String> params = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            params.add("search=" + URLEncoder.encode(query, StandardCharsets.UTF_8));
        }
        if (preferredLang != null && !preferredLang.isBlank()) {
            params.add("languages=" + URLEncoder.encode(preferredLang, StandardCharsets.UTF_8));
        }
        if (pageSize > 0) {
            params.add("page_size=" + pageSize);
        }

        String qs = params.isEmpty() ? "" : ("?" + String.join("&", params));
        return get(qs);
    }
}
