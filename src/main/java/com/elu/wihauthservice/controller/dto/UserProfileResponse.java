package com.elu.wihauthservice.controller.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserProfileResponse {
    private String email;
    private String username;
    private String profilePictureUrl;
}
