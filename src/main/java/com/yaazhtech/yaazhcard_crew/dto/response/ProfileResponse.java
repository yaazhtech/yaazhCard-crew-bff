package com.yaazhtech.yaazhcard_crew.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileResponse {

    private String id;
    private String fullName;
    private String email;
    private String createdAt;
}