package com.relatos.users.dto;

import java.time.Instant;

public class AuthValidateResponse {
    private boolean valid;
    private String jwt;
    private Instant expiresAt;

    public AuthValidateResponse() {
    }

    public AuthValidateResponse(boolean valid, String jwt, Instant expiresAt) {
        this.valid = valid;
        this.jwt = jwt;
        this.expiresAt = expiresAt;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getJwt() {
        return jwt;
    }

    public void setJwt(String jwt) {
        this.jwt = jwt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
