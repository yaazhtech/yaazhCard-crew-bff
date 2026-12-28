package com.yaazhtech.yaazhcard_crew.service;

import com.yaazhtech.yaazhcard_crew.dto.request.LoginRequest;
import com.yaazhtech.yaazhcard_crew.dto.request.SignupRequest;
import com.yaazhtech.yaazhcard_crew.dto.response.AuthResponse;
import com.yaazhtech.yaazhcard_crew.dto.response.UserResponse;
import com.yaazhtech.yaazhcard_crew.entity.AuthProvider;
import com.yaazhtech.yaazhcard_crew.entity.User;
import com.yaazhtech.yaazhcard_crew.exception.EmailAlreadyExistsException;
import com.yaazhtech.yaazhcard_crew.repository.UserRepository;
import com.yaazhtech.yaazhcard_crew.security.CustomUserDetails;
import com.yaazhtech.yaazhcard_crew.security.TokenProvider;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Data
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthResponse signup(SignupRequest request) {

        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(normalizedEmail);
        user.setAuthProvider(AuthProvider.LOCAL.toString());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        CustomUserDetails userDetails = new CustomUserDetails(
                savedUser.getId().toString(),
                savedUser.getEmail(),
                savedUser.getPassword(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                java.util.List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                )
        );

        String accessToken = tokenProvider.generate(userDetails);

        UserResponse userResponse = new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail()
        );

        return new AuthResponse(
                "User registered successfully",
                accessToken,
                "Bearer",
                userResponse
        );
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();

        String accessToken = tokenProvider.generate(user);

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );

        return new AuthResponse(
                "Login successful",
                accessToken,
                "Bearer",
                userResponse);
    }
}

