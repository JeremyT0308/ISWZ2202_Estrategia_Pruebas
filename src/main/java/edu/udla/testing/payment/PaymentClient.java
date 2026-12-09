package edu.udla.testing.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Consumidor HTTP real usado tanto en Pact como en WireMock. */
public final class PaymentClient {
    private final String baseUrl;
    private final ObjectMapper json;
    private final HttpClient client;

    public PaymentClient(String baseUrl) {
        this(baseUrl, new ObjectMapper(), HttpClient.newHttpClient());
    }

    PaymentClient(String baseUrl, ObjectMapper json, HttpClient client) {
        this.baseUrl = Objects.requireNonNull(baseUrl).replaceAll("/+$", "");
        this.json = Objects.requireNonNull(json);
        this.client = Objects.requireNonNull(client);
    }

    public AuthorizationResult authorize(AuthorizationRequest body)
            throws IOException, InterruptedException {
        String payload = json.writeValueAsString(Objects.requireNonNull(body));
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/payments/authorize"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = client.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        JsonNode data = json.readTree(response.body());
        return new AuthorizationResult(
                response.statusCode(),
                data.path("approved").asBoolean(false),
                data.path("authorizationId").asText(null),
                data.path("errorCode").asText(null));
    }
}
