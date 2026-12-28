package com.yaazhtech.yaazhcard_crew.controller;

import com.yaazhtech.yaazhcard_crew.dto.request.GoogleAuthRequest;
import com.yaazhtech.yaazhcard_crew.dto.request.LoginRequest;
import com.yaazhtech.yaazhcard_crew.dto.request.SignupRequest;
import com.yaazhtech.yaazhcard_crew.dto.response.AuthResponse;
import com.yaazhtech.yaazhcard_crew.service.AuthService;
import com.yaazhtech.yaazhcard_crew.service.GoogleAuthService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final GoogleAuthService googleAuthService;


    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(
            @Valid @RequestBody GoogleAuthRequest request
    ) {
        return ResponseEntity.ok(
                googleAuthService.authenticate(request)
        );
    }

}
