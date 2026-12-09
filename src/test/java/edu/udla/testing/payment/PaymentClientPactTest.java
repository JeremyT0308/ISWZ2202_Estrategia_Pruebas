package edu.udla.testing.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.core.model.annotations.Pact;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.RequestResponsePact;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(PactConsumerTestExt.class)
class PaymentClientPactTest {

    @Pact(consumer = "CheckoutWeb", provider = "PaymentsAPI")
    public RequestResponsePact approved(PactDslWithProvider pact) {
        return pact
                .given("existe una orden aprobable")
                .uponReceiving("autorizar una orden valida")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body("{\"orderId\":\"ORDER-001\",\"amount\":120.00}")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body("{\"approved\":true,\"authorizationId\":\"AUTH-123\"}")
                .toPact();
    }

    @Pact(consumer = "CheckoutWeb", provider = "PaymentsAPI")
    public RequestResponsePact invalidAmount(PactDslWithProvider pact) {
        return pact
                .given("existe una orden con monto invalido")
                .uponReceiving("rechazar un monto negativo")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body("{\"orderId\":\"ORDER-INVALID\",\"amount\":-1.00}")
                .willRespondWith()
                .status(400)
                .headers(Map.of("Content-Type", "application/json"))
                .body("{\"approved\":false,\"errorCode\":\"INVALID_AMOUNT\"}")
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "approved", pactVersion = PactSpecVersion.V3)
    @DisplayName("Pact: el consumidor interpreta HTTP 200 correctamente")
    void approvedContractIsRespected(MockServer mockServer) throws Exception {
        // Preparar
        PaymentClient client = new PaymentClient(mockServer.getUrl());
        // Ejecutar
        AuthorizationResult result = client.authorize(
                new AuthorizationRequest("ORDER-001", new BigDecimal("120.00")));
        // Verificar
        assertEquals(200, result.statusCode());
        assertTrue(result.approved());
        assertEquals("AUTH-123", result.authorizationId());
        assertNull(result.errorCode());
    }

    @Test
    @PactTestFor(pactMethod = "invalidAmount", pactVersion = PactSpecVersion.V3)
    @DisplayName("Pact: el consumidor interpreta HTTP 400 con codigo de error")
    void invalidAmountContractIsRespected(MockServer mockServer) throws Exception {
        PaymentClient client = new PaymentClient(mockServer.getUrl());
        AuthorizationResult result = client.authorize(
                new AuthorizationRequest("ORDER-INVALID", new BigDecimal("-1.00")));
        assertEquals(400, result.statusCode());
        assertFalse(result.approved());
        assertEquals("INVALID_AMOUNT", result.errorCode());
        assertNull(result.authorizationId());
    }
}
