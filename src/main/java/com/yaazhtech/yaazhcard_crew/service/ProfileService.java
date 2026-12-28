package com.yaazhtech.yaazhcard_crew.service;

import com.yaazhtech.yaazhcard_crew.dto.response.ProfileResponse;
import com.yaazhtech.yaazhcard_crew.entity.User;
import com.yaazhtech.yaazhcard_crew.exception.ResourceNotFoundException;
import com.yaazhtech.yaazhcard_crew.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;

    public ProfileResponse getProfile(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}