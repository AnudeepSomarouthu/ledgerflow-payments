package com.ledgerflow.dto;

public record AuthResponse(String token, String tokenType, long expiresInMs) {
}
