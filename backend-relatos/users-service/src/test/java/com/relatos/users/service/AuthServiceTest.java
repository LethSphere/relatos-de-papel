package com.relatos.users.service;

import com.relatos.users.dto.AuthTokenRequest;
import com.relatos.users.dto.AuthTokenResponse;
import com.relatos.users.dto.AuthValidateResponse;
import com.relatos.users.entity.UserAccount;
import com.relatos.users.exception.UnauthorizedException;
import com.relatos.users.repository.UserAccountRepository;
import com.relatos.users.security.AuthenticatedUser;
import com.relatos.users.security.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserAccountRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private OpaqueTokenStoreService opaqueTokenStoreService;

    private AuthService authService;
    private UserAccount user;

    @BeforeEach
    void setUp() {
        authService = new AuthService(repository, passwordEncoder, jwtService, opaqueTokenStoreService, 30);
        user = new UserAccount();
        user.setId(1L);
        user.setEmail("lucia@relatosdepapel.com");
        user.setPasswordHash("hash");
        user.setFullName("Lucia");
        user.setRole("ROLE_CUSTOMER");
        user.setActive(true);
    }

    @Test
    void issueOpaqueTokenStoresJwtAndReturnsOpaqueToken() {
        AuthTokenRequest request = new AuthTokenRequest();
        request.setEmail("lucia@relatosdepapel.com");
        request.setPassword("123456");

        when(repository.findByEmailIgnoreCase("lucia@relatosdepapel.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "hash")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        AuthTokenResponse response = authService.issueOpaqueToken(request);

        ArgumentCaptor<String> opaqueCaptor = ArgumentCaptor.forClass(String.class);
        verify(opaqueTokenStoreService).store(opaqueCaptor.capture(), eq("jwt-token"), eq(Duration.ofMinutes(30)));

        assertThat(response.getOpaqueToken()).isEqualTo(opaqueCaptor.getValue());
        assertThat(response.getOpaqueToken()).isNotBlank();
        assertThat(response.getExpiresAt()).isAfter(Instant.now().minusSeconds(1));
    }

    @Test
    void issueOpaqueTokenRejectsWrongPassword() {
        AuthTokenRequest request = new AuthTokenRequest();
        request.setEmail("lucia@relatosdepapel.com");
        request.setPassword("bad-password");

        when(repository.findByEmailIgnoreCase("lucia@relatosdepapel.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("bad-password", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.issueOpaqueToken(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Credenciales inválidas");

        verify(opaqueTokenStoreService, never()).store(any(), any(), any());
    }

    @Test
    void validateOpaqueTokenReturnsJwtAndExpiration() {
        Instant expiration = Instant.parse("2026-06-18T15:00:00Z");
        when(opaqueTokenStoreService.findJwt("opaque-token")).thenReturn(Optional.of("jwt-token"));
        when(jwtService.extractExpiration("jwt-token")).thenReturn(expiration);

        AuthValidateResponse response = authService.validateOpaqueToken("opaque-token");

        assertThat(response.isValid()).isTrue();
        assertThat(response.getJwt()).isEqualTo("jwt-token");
        assertThat(response.getExpiresAt()).isEqualTo(expiration);
    }

    @Test
    void validateOpaqueTokenRemovesExpiredJwt() {
        when(opaqueTokenStoreService.findJwt("opaque-token")).thenReturn(Optional.of("jwt-token"));
        when(jwtService.extractExpiration("jwt-token")).thenThrow(ExpiredJwtException.class);

        assertThatThrownBy(() -> authService.validateOpaqueToken("opaque-token"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("El token opaco ha expirado o es inválido");

        verify(opaqueTokenStoreService).remove("opaque-token");
    }

    @Test
    void refreshOpaqueTokenInvalidatesOldOpaqueTokenAndStoresNewOne() {
        when(opaqueTokenStoreService.findJwt("old-opaque")).thenReturn(Optional.of("old-jwt"));
        when(jwtService.extractExpiration("old-jwt")).thenReturn(Instant.now().plusSeconds(60));
        when(jwtService.toAuthenticatedUser("old-jwt"))
                .thenReturn(new AuthenticatedUser(1L, "lucia@relatosdepapel.com", "Lucia", "ROLE_CUSTOMER"));
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("new-jwt");

        AuthTokenResponse response = authService.refreshOpaqueToken("old-opaque");

        verify(opaqueTokenStoreService).remove("old-opaque");
        verify(opaqueTokenStoreService).store(eq(response.getOpaqueToken()), eq("new-jwt"), eq(Duration.ofMinutes(30)));
        assertThat(response.getOpaqueToken()).isNotBlank();
    }
}
