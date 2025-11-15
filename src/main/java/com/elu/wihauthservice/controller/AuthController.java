package com.elu.wihauthservice.controller;

import com.elu.wihauthservice.dto.ProfileResponseDto;
import com.elu.wihauthservice.dto.ResponseDto;
import com.elu.wihauthservice.dto.UpdateFcmTokenRequestDto;
import com.elu.wihauthservice.dto.login.LoginRequestDto;
import com.elu.wihauthservice.dto.login.LoginResponseDto;
import com.elu.wihauthservice.dto.signup.SignUpRequestDto;
import com.elu.wihauthservice.dto.signup.SignUpResponseDto;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.repo.UsersRepo;
import com.elu.wihauthservice.service.AuthService;
import com.elu.wihauthservice.service.OtpService;
import com.elu.wihauthservice.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.ws.rs.core.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
//@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final OtpService otpService;
    private final JwtUtil jwtUtil;
    private final UsersRepo usersRepo;
    private AuthService authService;

    public AuthController(AuthService authService, OtpService otpService, JwtUtil jwtUtil, UsersRepo usersRepo) {
        this.authService = authService;
        this.otpService = otpService;
        this.jwtUtil = jwtUtil;
        this.usersRepo = usersRepo;
    }

    private Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    @PostMapping("/profile")
    public ResponseEntity<ProfileResponseDto> getProfile(@RequestBody LoginRequestDto loginRequestDto) {
        try {

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @PostMapping("/update-fcm-token")
    public ResponseEntity<ResponseDto> updateFcmToken(@RequestBody UpdateFcmTokenRequestDto loginRequestDto) {
        try {
            LOGGER.info(loginRequestDto.toString());
            Users exisitingUser = usersRepo.findByEmail(loginRequestDto.getEmail()).orElseThrow(() -> new Exception("User not found"));
            exisitingUser.setFcmToken(loginRequestDto.getFcmToken());
            usersRepo.save(exisitingUser);
            ResponseDto responseDto = ResponseDto.builder()
                    .status("success")
                    .message("fmc token updated successfully")
                    .registered(exisitingUser.getRegistered())
                    .success(true)
                    .subscribed(exisitingUser.getSubscribed())
                    .code("200")
                    .build();
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            ResponseDto responseDto = ResponseDto.builder()
                    .code("500")
                    .subscribed(false)
                    .registered(false)
                    .success(false)
                    .status("failed")
                    .message(e.getMessage()).build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseDto);
        }
    }


    @PostMapping("/signup")
    public ResponseEntity<SignUpResponseDto> signup(@RequestBody SignUpRequestDto request) {
        System.out.println("this is inside signup" + request.toString());
        try {
            return authService.register(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {

        try {
            return authService.authenticate(request);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/jwt/test")
    public ResponseEntity<ResponseDto> testingJwt(HttpServletRequest request) {
        System.out.println("=== /jwt/test called ===");

        String jwt = null;
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            System.out.println("Found cookies:");
            for (Cookie cookie : cookies) {
                System.out.println("Cookie name: " + cookie.getName() + ", value: " + cookie.getValue());
                if ("jwt".equals(cookie.getName())) {
                    jwt = cookie.getValue();
                    System.out.println("JWT found in cookie: " + jwt);
                    break;
                }
            }
        } else {
            System.out.println("No cookies found in request.");
        }

        if (jwt != null) {
            try {
                String email = jwtUtil.extractEmail(jwt);
                System.out.println("Email extracted from JWT: " + email);
                Users existingUser = usersRepo.findByEmail(email).orElseThrow(() -> new  RuntimeException("User not found"));
                ResponseDto responseDto = ResponseDto.builder().
                        userExist(true)
                        .success(true)
                        .status("success")
                        .code(existingUser.getProfilePictureUrl())
                        .message(email)
                        .registered(existingUser.getRegistered())
                        .subscribed(existingUser.getSubscribed())
                        .build();
                return ResponseEntity.ok(responseDto);
            } catch (Exception e) {
                System.out.println("Error extracting email from JWT: " + e.getMessage());
                ResponseDto responseDto = ResponseDto.builder().
                        userExist(true)
                        .success(true)
                        .status("success")
                        .code("200")
                        .message("error with extracting email from JWT")
                        .build();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseDto);
            }
        } else {
            System.out.println("JWT not found in cookies.");
             ResponseDto responseDto = ResponseDto.builder().
                    userExist(false)
                    .success(false)
                    .status("user not found")
                    .code("401")
                    .message("User not found")
                    .build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseDto);
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body("Logout successful");
    }

    @PostMapping("/check-mail")
    public ResponseEntity<ResponseDto> checkMail(@RequestBody String email) {
        LOGGER.info("checkMail with request " + email);
        try {
            return authService.checkMail(email);
        } catch (Exception e) {
            ResponseDto response = ResponseDto.builder()
                    .success(false)
                    .userExist(false)
                    .status("ERROR")
                    .message("Internal server error: " + e.getMessage())
                    .code(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ResponseDto> verifyOtp(@RequestBody Map<String, String> otp) {
        LOGGER.info("verifyOtp with request " + otp.toString());
        try {
            return otpService.verifyOtp(otp.get("otp"), otp.get("email"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
