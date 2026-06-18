package com.relatos.users.service;

import com.relatos.users.dto.AuthTokenRequest;
import com.relatos.users.dto.AuthTokenResponse;
import com.relatos.users.dto.AuthValidateResponse;
import com.relatos.users.entity.UserAccount;
import com.relatos.users.exception.UnauthorizedException;
import com.relatos.users.repository.UserAccountRepository;
import com.relatos.users.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OpaqueTokenStoreService opaqueTokenStoreService;
    private final Duration opaqueExpiration;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            UserAccountRepository repository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            OpaqueTokenStoreService opaqueTokenStoreService,
            @Value("${security.jwt.opaque-expiration-minutes}") long opaqueExpirationMinutes
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.opaqueTokenStoreService = opaqueTokenStoreService;
        this.opaqueExpiration = Duration.ofMinutes(opaqueExpirationMinutes);
    }

    @Transactional
    public AuthTokenResponse issueOpaqueToken(AuthTokenRequest request) {
        UserAccount user = repository.findByEmailIgnoreCase(request.getEmail().trim())
                .filter(candidate -> Boolean.TRUE.equals(candidate.getActive()))
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales inválidas");
        }

        return issueNewOpaqueToken(user);
    }

    public AuthValidateResponse validateOpaqueToken(String opaqueToken) {
        String jwt = opaqueTokenStoreService.findJwt(opaqueToken.trim())
                .orElseThrow(() -> new UnauthorizedException("El token opaco no es válido"));

        try {
            Instant expiresAt = jwtService.extractExpiration(jwt);
            return new AuthValidateResponse(true, jwt, expiresAt);
        } catch (JwtException exception) {
            opaqueTokenStoreService.remove(opaqueToken);
            throw new UnauthorizedException("El token opaco ha expirado o es inválido");
        }
    }

    @Transactional
    public AuthTokenResponse refreshOpaqueToken(String opaqueToken) {
        AuthValidateResponse validation = validateOpaqueToken(opaqueToken);
        String jwt = validation.getJwt();
        Long userId = jwtService.toAuthenticatedUser(jwt).getId();
        UserAccount user = repository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("No se encontró el usuario del token"));

        opaqueTokenStoreService.remove(opaqueToken);
        return issueNewOpaqueToken(user);
    }

    private AuthTokenResponse issueNewOpaqueToken(UserAccount user) {
        String jwt = jwtService.generateToken(user);
        String opaqueToken = generateOpaqueToken();
        opaqueTokenStoreService.store(opaqueToken, jwt, opaqueExpiration);
        return new AuthTokenResponse(opaqueToken, Instant.now().plus(opaqueExpiration));
    }

    private String generateOpaqueToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
