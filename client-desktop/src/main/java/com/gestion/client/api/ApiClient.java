package com.gestion.client.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Client HTTP simple pour consommer l'API REST Spring Boot.
 * Base URL par defaut : http://localhost:8080/api
 */
public class ApiClient {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080/api";
    private final String baseUrl;
    private final HttpClient httpClient;

    public ApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newHttpClient();
    }

    // ---------- Methodes generiques ----------

    public List<Map<String, Object>> getList(String path) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", path, null);
        checkStatus(response);
        return JsonUtil.parseArrayOfObjects(response.body());
    }

    public Map<String, Object> getObject(String path) throws IOException, InterruptedException {
        HttpResponse<String> response = send("GET", path, null);
        checkStatus(response);
        return JsonUtil.parseObject(response.body());
    }

    public Map<String, Object> post(String path, Map<String, Object> body) throws IOException, InterruptedException {
        HttpResponse<String> response = send("POST", path, JsonUtil.toJson(body));
        checkStatus(response);
        if (response.body() == null || response.body().isBlank()) return Map.of();
        return JsonUtil.parseObject(response.body());
    }

    public Map<String, Object> put(String path, Map<String, Object> body) throws IOException, InterruptedException {
        HttpResponse<String> response = send("PUT", path, JsonUtil.toJson(body));
        checkStatus(response);
        if (response.body() == null || response.body().isBlank()) return Map.of();
        return JsonUtil.parseObject(response.body());
    }

    public void delete(String path) throws IOException, InterruptedException {
        HttpResponse<String> response = send("DELETE", path, null);
        checkStatus(response);
    }

    // ---------- Interne ----------

    private HttpResponse<String> send(String method, String path, String jsonBody) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

        HttpRequest.BodyPublisher publisher = jsonBody == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8);

        switch (method) {
            case "GET": builder.GET(); break;
            case "POST": builder.POST(publisher); break;
            case "PUT": builder.PUT(publisher); break;
            case "DELETE": builder.DELETE(); break;
            default: throw new IllegalArgumentException("Methode non supportee : " + method);
        }

        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void checkStatus(HttpResponse<String> response) throws IOException {
        int code = response.statusCode();
        if (code >= 400) {
            throw new IOException("Erreur API (HTTP " + code + ") : " + response.body());
        }
    }

    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
