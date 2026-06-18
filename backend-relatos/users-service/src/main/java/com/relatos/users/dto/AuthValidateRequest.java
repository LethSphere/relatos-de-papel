package com.relatos.users.dto;

import jakarta.validation.constraints.NotBlank;

public class AuthValidateRequest {
    @NotBlank
    private String opaqueToken;

    public String getOpaqueToken() {
        return opaqueToken;
    }

    public void setOpaqueToken(String opaqueToken) {
        this.opaqueToken = opaqueToken;
    }
}
