package com.yaazhtech.yaazhcard_crew.dto.request;

import javax.validation.constraints.*;
import lombok.Data;

@Data
public class GoogleAuthRequest {

    @NotBlank(message = "Google ID token is required")
    private String idToken;
}