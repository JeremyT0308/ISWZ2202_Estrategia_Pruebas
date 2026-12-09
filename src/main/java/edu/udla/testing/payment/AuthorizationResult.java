package edu.udla.testing.payment;

public record AuthorizationResult(
        int statusCode, boolean approved, String authorizationId, String errorCode) { }
