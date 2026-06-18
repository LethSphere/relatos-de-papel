package com.relatos.users.controller;

import com.relatos.users.dto.AuthRefreshRequest;
import com.relatos.users.dto.AuthTokenRequest;
import com.relatos.users.dto.AuthTokenResponse;
import com.relatos.users.dto.AuthValidateRequest;
import com.relatos.users.dto.AuthValidateResponse;
import com.relatos.users.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/token")
    public ResponseEntity<AuthTokenResponse> token(@Valid @RequestBody AuthTokenRequest request) {
        return ResponseEntity.ok(authService.issueOpaqueToken(request));
    }

    @PostMapping("/validate")
    public ResponseEntity<AuthValidateResponse> validate(@Valid @RequestBody AuthValidateRequest request) {
        return ResponseEntity.ok(authService.validateOpaqueToken(request.getOpaqueToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthTokenResponse> refresh(@Valid @RequestBody AuthRefreshRequest request) {
        return ResponseEntity.ok(authService.refreshOpaqueToken(request.getOpaqueToken()));
    }
}
