package com.yaazhtech.yaazhcard_crew.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;

import com.yaazhtech.yaazhcard_crew.dto.request.GoogleAuthRequest;
import com.yaazhtech.yaazhcard_crew.dto.response.AuthResponse;
import com.yaazhtech.yaazhcard_crew.dto.response.UserResponse;

import com.yaazhtech.yaazhcard_crew.entity.AuthProvider;
import com.yaazhtech.yaazhcard_crew.entity.User;

import com.yaazhtech.yaazhcard_crew.repository.UserRepository;
import com.yaazhtech.yaazhcard_crew.security.CustomUserDetails;
import com.yaazhtech.yaazhcard_crew.security.TokenProvider;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {

    private final GoogleIdTokenVerifier googleIdTokenVerifier;
    private final UserRepository userRepository;
    private final TokenProvider tokenProvider;

    public AuthResponse authenticate(GoogleAuthRequest request) {

        GoogleIdToken.Payload payload;

        try {
            GoogleIdToken googleIdToken =
                    googleIdTokenVerifier.verify(request.getIdToken());

            if (googleIdToken == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid or expired Google ID token"
                );
            }

            payload = googleIdToken.getPayload();

        } catch (GeneralSecurityException | IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Google token verification failed"
            );
        }

        String googleId = payload.getSubject();

        String email = payload.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String fullName = (String) payload.get("name");

        Object emailVerified = payload.get("email_verified");

        if (!Boolean.TRUE.equals(emailVerified)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Google email is not verified"
            );
        }

        if (googleId == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Required Google account information is missing"
            );
        }

        if (fullName == null || fullName.isBlank()) {
            fullName = email.split("@")[0];
        }

        User user = userRepository.findByGoogleId(googleId)
                .orElse(null);

        if (user == null) {

            User existingUser = userRepository.findByEmail(email)
                    .orElse(null);

            if (existingUser != null) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "An account with this email already exists. " +
                                "Please log in using your password first."
                );
            }

            user = new User();

            user.setFullName(fullName);
            user.setEmail(email);
            user.setGoogleId(googleId);
            user.setAuthProvider(AuthProvider.GOOGLE.toString());
            user.setPassword(null);

            user = userRepository.save(user);
        }

        CustomUserDetails userDetails = new CustomUserDetails(
                user.getId().toString(),
                user.getEmail(),
                user.getPassword(),
                user.getFullName(),
                user.getEmail(),
                List.of(
                        new SimpleGrantedAuthority("ROLE_USER")
                )
        );

        String accessToken = tokenProvider.generate(userDetails);

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail()
        );

        return new AuthResponse(
                "Google authentication successful",
                accessToken,
                "Bearer",
                userResponse
        );
    }
}