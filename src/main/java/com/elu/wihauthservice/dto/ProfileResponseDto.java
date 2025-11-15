package com.elu.wihauthservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ProfileResponseDto {

    private String email;
    private String username;
    private String profilePictureUrl;
    private Boolean subscribe;
}
