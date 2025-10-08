package com.elu.wihauthservice.service;

import com.elu.wihauthservice.dto.ResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

public interface OtpService {

    public ResponseEntity<ResponseDto> sendOtp(String email);

    public ResponseEntity<ResponseDto> verifyOtp(String otp, String email);
}
