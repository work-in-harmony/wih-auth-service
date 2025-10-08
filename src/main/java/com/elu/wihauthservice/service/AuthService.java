package com.elu.wihauthservice.service;

import com.elu.wihauthservice.dto.ResponseDto;
import com.elu.wihauthservice.dto.login.LoginRequestDto;
import com.elu.wihauthservice.dto.login.LoginResponseDto;
import com.elu.wihauthservice.dto.signup.SignUpRequestDto;
import com.elu.wihauthservice.dto.signup.SignUpResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthService {
    ResponseEntity<LoginResponseDto> authenticate(LoginRequestDto request);

    ResponseEntity<SignUpResponseDto> register(SignUpRequestDto request);

    ResponseEntity<ResponseDto> checkMail(String email);
}
