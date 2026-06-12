package com.resumescreener.service;

import com.resumescreener.dto.request.LoginRequest;
import com.resumescreener.dto.request.RefreshTokenRequest;
import com.resumescreener.dto.request.RegisterRequest;
import com.resumescreener.dto.response.AuthResponse;
import com.resumescreener.entity.Role;
import com.resumescreener.entity.User;
import com.resumescreener.exception.DuplicateResourceException;
import com.resumescreener.exception.UnauthorizedException;
import com.resumescreener.repository.UserRepository;
import com.resumescreener.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository        userRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtTokenProvider      tokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException(
                    "An account with email " + req.getEmail() + " already exists");
        }

        User user = User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(Role.ROLE_USER)
                .build();
        user = userRepository.save(user);

        String access  = tokenProvider.generateAccessToken(user.getEmail(), user.getRole().name());
        String refresh = tokenProvider.generateRefreshToken(user.getEmail());
        user.setRefreshToken(refresh);
        userRepository.save(user);

        return buildResponse(user, access, refresh);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        String access  = tokenProvider.generateAccessToken(user.getEmail(), user.getRole().name());
        String refresh = tokenProvider.generateRefreshToken(user.getEmail());
        user.setRefreshToken(refresh);
        userRepository.save(user);

        return buildResponse(user, access, refresh);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest req) {
        String token = req.getRefreshToken();

        if (!tokenProvider.validateToken(token)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        String email = tokenProvider.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (!token.equals(user.getRefreshToken())) {
            throw new UnauthorizedException("Refresh token mismatch — please log in again");
        }

        String newAccess  = tokenProvider.generateAccessToken(user.getEmail(), user.getRole().name());
        String newRefresh = tokenProvider.generateRefreshToken(user.getEmail());
        user.setRefreshToken(newRefresh);
        userRepository.save(user);

        return buildResponse(user, newAccess, newRefresh);
    }

    private AuthResponse buildResponse(User user, String access, String refresh) {
        return AuthResponse.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessExpirationMs() / 1000)
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().name())
                .build();
    }
}
