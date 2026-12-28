package com.yaazhtech.yaazhcard_crew.controller;

import com.yaazhtech.yaazhcard_crew.dto.response.ProfileResponse;
import com.yaazhtech.yaazhcard_crew.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    public ProfileResponse getProfile(Authentication authentication) {
        return profileService.getProfile(authentication);
    }
}