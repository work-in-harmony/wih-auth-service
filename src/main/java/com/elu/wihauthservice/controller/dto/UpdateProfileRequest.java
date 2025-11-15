package com.elu.wihauthservice.controller.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UpdateProfileRequest {
    private String email;       // unique identifier
    private String username;
    private String password;    // optional
    private String avatarUrl;
}
