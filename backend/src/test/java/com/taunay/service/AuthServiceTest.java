package com.taunay.service;

import com.taunay.dto.request.LoginRequest;
import com.taunay.dto.request.RefreshTokenRequest;
import com.taunay.dto.response.AuthResponse;
import com.taunay.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "password";
    private static final String ACCESS_TOKEN = "access.token.here";
    private static final String REFRESH_TOKEN = "refresh.token.here";
    private static final long EXPIRATION = 300000L;

    @BeforeEach
    void setUp() {
        // Common setup if needed
    }

    @Test
    @DisplayName("login - should return tokens on valid credentials")
    void login_ValidCredentials_ReturnsTokens() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setUsername(USERNAME);
        request.setPassword(PASSWORD);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getName()).thenReturn(USERNAME);
        when(tokenProvider.generateAccessToken(USERNAME)).thenReturn(ACCESS_TOKEN);
        when(tokenProvider.generateRefreshToken(USERNAME)).thenReturn(REFRESH_TOKEN);
        when(tokenProvider.getAccessTokenExpiration()).thenReturn(EXPIRATION);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo(ACCESS_TOKEN);
        assertThat(response.getRefreshToken()).isEqualTo(REFRESH_TOKEN);
        assertThat(response.getExpiresIn()).isEqualTo(EXPIRATION / 1000);
    }

    @Test
    @DisplayName("login - should throw exception on invalid credentials")
    void login_InvalidCredentials_ThrowsException() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setUsername(USERNAME);
        request.setPassword("wrong-password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // Act & Assert
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("refresh - should return new access token on valid refresh token")
    void refresh_ValidRefreshToken_ReturnsNewAccessToken() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken(REFRESH_TOKEN);

        when(tokenProvider.validateToken(REFRESH_TOKEN)).thenReturn(true);
        when(tokenProvider.getUsernameFromToken(REFRESH_TOKEN)).thenReturn(USERNAME);
        when(tokenProvider.generateAccessToken(USERNAME)).thenReturn(ACCESS_TOKEN);
        when(tokenProvider.getAccessTokenExpiration()).thenReturn(EXPIRATION);

        // Act
        AuthResponse response = authService.refresh(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo(ACCESS_TOKEN);
        assertThat(response.getRefreshToken()).isEqualTo(REFRESH_TOKEN);
        assertThat(response.getExpiresIn()).isEqualTo(EXPIRATION / 1000);
    }

    @Test
    @DisplayName("refresh - should throw exception on invalid refresh token")
    void refresh_InvalidRefreshToken_ThrowsException() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("invalid.token");

        when(tokenProvider.validateToken("invalid.token")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.refresh(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Refresh token inválido");
    }
}
