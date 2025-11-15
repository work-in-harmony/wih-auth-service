package com.elu.wihauthservice.dto.login;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDto {
    private boolean success;      // true if login successful, false otherwise
    private String message;       // e.g. "Login successful", "Invalid email or password"

    // Success-specific
    private String token;         // JWT token (if login success)
    private String refreshToken;  // Optional: for renewing session
    private String email;         // User email
    private String role;          // User role (ADMIN/USER/etc.)

    private Boolean registered;
    private Boolean subscribed;

    // Failure-specific (optional)
    private String errorCode;     // e.g. "INVALID_CREDENTIALS", "ACCOUNT_LOCKED"
}