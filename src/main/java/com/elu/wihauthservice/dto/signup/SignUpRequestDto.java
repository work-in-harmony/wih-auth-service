package com.elu.wihauthservice.dto.signup;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class SignUpRequestDto {
    private String username;
    private String password;
    private String email;
    private String profilePictureUrl;
}
