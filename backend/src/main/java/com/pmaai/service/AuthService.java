package com.pmaai.service;

import com.pmaai.dto.auth.AuthRequest;
import com.pmaai.dto.auth.AuthResponse;
import com.pmaai.dto.auth.RegisterRequest;
import com.pmaai.entity.User;
import com.pmaai.exception.ApiException;
import com.pmaai.repository.UserRepository;
import com.pmaai.security.AppUserDetails;
import com.pmaai.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ApiException("Email is already registered");
        }

        User user = userRepository.save(User.builder()
            .name(request.getName())
            .email(normalizedEmail)
            .password(passwordEncoder.encode(request.getPassword()))
            .build());

        log.info("Registered user {}", user.getEmail());
        return buildAuthResponse(user);
    }

    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase(), request.getPassword())
        );

        AppUserDetails principal = (AppUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
            .orElseThrow(() -> new ApiException("Authenticated user could not be loaded"));

        log.info("User logged in {}", user.getEmail());
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        AppUserDetails userDetails = new AppUserDetails(user);
        String token = jwtService.generateToken(userDetails, user.getId(), user.getName());
        return AuthResponse.builder()
            .token(token)
            .userId(user.getId())
            .name(user.getName())
            .email(user.getEmail())
            .build();
    }
}
