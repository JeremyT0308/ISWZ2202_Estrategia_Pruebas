package edu.udla.testing.payment;

import java.math.BigDecimal;

public record AuthorizationRequest(String orderId, BigDecimal amount) { }
