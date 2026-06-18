package com.relatos.gateway.dto;

public class AuthValidateRequest {
    private String opaqueToken;

    public AuthValidateRequest() {
    }

    public AuthValidateRequest(String opaqueToken) {
        this.opaqueToken = opaqueToken;
    }

    public String getOpaqueToken() {
        return opaqueToken;
    }

    public void setOpaqueToken(String opaqueToken) {
        this.opaqueToken = opaqueToken;
    }
}
