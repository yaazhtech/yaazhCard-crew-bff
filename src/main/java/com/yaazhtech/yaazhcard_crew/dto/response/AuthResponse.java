package com.yaazhtech.yaazhcard_crew.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String message;
    private String accessToken;
    private String tokenType;
    private UserResponse user;
}
