package com.elu.wihauthservice.dto.signup;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignUpResponseDto {
    private boolean success;      // true if login successful, false otherwise
    private String message;       // e.g. "Login successful", "Invalid email or password"
    private String errorCode;     // e.g. "INVALID_CREDENTIALS", "ACCOUNT_LOCKED"
}
