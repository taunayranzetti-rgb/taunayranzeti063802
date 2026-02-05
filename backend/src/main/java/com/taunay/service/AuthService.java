package com.taunay.service;

import com.taunay.dto.request.LoginRequest;
import com.taunay.dto.request.RefreshTokenRequest;
import com.taunay.dto.response.AuthResponse;
import com.taunay.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String accessToken = tokenProvider.generateAccessToken(authentication.getName());
        String refreshToken = tokenProvider.generateRefreshToken(authentication.getName());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(tokenProvider.getAccessTokenExpiration() / 1000)
                .build();
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        if (!tokenProvider.validateToken(request.getRefreshToken())) {
            throw new IllegalArgumentException("Refresh token inválido");
        }

        String username = tokenProvider.getUsernameFromToken(request.getRefreshToken());
        String accessToken = tokenProvider.generateAccessToken(username);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(request.getRefreshToken())
                .expiresIn(tokenProvider.getAccessTokenExpiration() / 1000)
                .build();
    }
}
