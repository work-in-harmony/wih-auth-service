package com.elu.wihauthservice.dto.login;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class LoginRequestDto {
    private String email;
    private String password;
}
