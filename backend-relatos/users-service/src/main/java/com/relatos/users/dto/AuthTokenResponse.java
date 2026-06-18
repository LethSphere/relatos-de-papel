package com.relatos.users.dto;

import java.time.Instant;

public class AuthTokenResponse {
    private String opaqueToken;
    private Instant expiresAt;

    public AuthTokenResponse() {
    }

    public AuthTokenResponse(String opaqueToken, Instant expiresAt) {
        this.opaqueToken = opaqueToken;
        this.expiresAt = expiresAt;
    }

    public String getOpaqueToken() {
        return opaqueToken;
    }

    public void setOpaqueToken(String opaqueToken) {
        this.opaqueToken = opaqueToken;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
