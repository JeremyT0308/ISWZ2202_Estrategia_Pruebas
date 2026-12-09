package edu.udla.testing.payment;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.*;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class PaymentClientWireMockTest {
    @RegisterExtension
    static WireMockExtension server = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    @DisplayName("WireMock: simula autorizacion 200 y el cliente lee los datos")
    void consumerHandlesApprovedStub() throws Exception {
        // Preparar
        server.stubFor(post(urlEqualTo("/payments/authorize"))
                .withRequestBody(matchingJsonPath("$.orderId", equalTo("ORDER-001")))
                .willReturn(okJson("{\"approved\":true,\"authorizationId\":\"AUTH-123\"}")));
        // Ejecutar
        AuthorizationResult result = new PaymentClient(server.baseUrl()).authorize(
                new AuthorizationRequest("ORDER-001", new BigDecimal("120.00")));
        // Verificar
        assertEquals(200, result.statusCode());
        assertTrue(result.approved());
        assertEquals("AUTH-123", result.authorizationId());
        server.verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }

    @Test
    @DisplayName("WireMock: simula error 400 y el cliente lee INVALID_AMOUNT")
    void consumerHandlesInvalidAmountStub() throws Exception {
        server.stubFor(post(urlEqualTo("/payments/authorize"))
                .withRequestBody(matchingJsonPath("$.orderId", equalTo("ORDER-INVALID")))
                .willReturn(aResponse().withStatus(400)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"approved\":false,\"errorCode\":\"INVALID_AMOUNT\"}")));
        AuthorizationResult result = new PaymentClient(server.baseUrl()).authorize(
                new AuthorizationRequest("ORDER-INVALID", new BigDecimal("-1.00")));
        assertEquals(400, result.statusCode());
        assertFalse(result.approved());
        assertEquals("INVALID_AMOUNT", result.errorCode());
        server.verify(1, postRequestedFor(urlEqualTo("/payments/authorize")));
    }
}
