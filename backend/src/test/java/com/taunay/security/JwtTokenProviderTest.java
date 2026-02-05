package com.taunay.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    private static final String SECRET = "mySuperSecretKeyForJWTTokenGenerationThatIsAtLeast256Bits";
    private static final long ACCESS_TOKEN_EXPIRATION = 300000L; // 5 minutes
    private static final long REFRESH_TOKEN_EXPIRATION = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider(SECRET, ACCESS_TOKEN_EXPIRATION, REFRESH_TOKEN_EXPIRATION);
    }

    @Test
    @DisplayName("generateAccessToken - should generate valid token")
    void generateAccessToken_ReturnsValidToken() {
        // Arrange
        String username = "testuser";

        // Act
        String token = tokenProvider.generateAccessToken(username);

        // Assert
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(tokenProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("generateRefreshToken - should generate valid token")
    void generateRefreshToken_ReturnsValidToken() {
        // Arrange
        String username = "testuser";

        // Act
        String token = tokenProvider.generateRefreshToken(username);

        // Assert
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(tokenProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("getUsernameFromToken - should extract username")
    void getUsernameFromToken_ReturnsUsername() {
        // Arrange
        String username = "testuser";
        String token = tokenProvider.generateAccessToken(username);

        // Act
        String extractedUsername = tokenProvider.getUsernameFromToken(token);

        // Assert
        assertThat(extractedUsername).isEqualTo(username);
    }

    @Test
    @DisplayName("validateToken - should return false for invalid token")
    void validateToken_InvalidToken_ReturnsFalse() {
        // Arrange
        String invalidToken = "invalid.token.here";

        // Act
        boolean isValid = tokenProvider.validateToken(invalidToken);

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("validateToken - should return false for tampered token")
    void validateToken_TamperedToken_ReturnsFalse() {
        // Arrange
        String token = tokenProvider.generateAccessToken("testuser");
        String tamperedToken = token + "tampered";

        // Act
        boolean isValid = tokenProvider.validateToken(tamperedToken);

        // Assert
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("getAccessTokenExpiration - should return configured expiration")
    void getAccessTokenExpiration_ReturnsConfiguredValue() {
        // Act
        long expiration = tokenProvider.getAccessTokenExpiration();

        // Assert
        assertThat(expiration).isEqualTo(ACCESS_TOKEN_EXPIRATION);
    }
}
