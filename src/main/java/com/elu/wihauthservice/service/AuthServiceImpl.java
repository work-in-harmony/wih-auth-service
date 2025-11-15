package com.elu.wihauthservice.service;

import com.elu.wihauthservice.dto.ResponseDto;
import com.elu.wihauthservice.dto.login.LoginRequestDto;
import com.elu.wihauthservice.dto.login.LoginResponseDto;
import com.elu.wihauthservice.dto.signup.SignUpRequestDto;
import com.elu.wihauthservice.dto.signup.SignUpResponseDto;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.model.enums.AuthProvider;
import com.elu.wihauthservice.model.enums.RoleTypeAuthorization;
import com.elu.wihauthservice.model.enums.RoleTypeUser;
import com.elu.wihauthservice.repo.UsersRepo;
import com.elu.wihauthservice.util.JwtUtil;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private AppUserDetailsService appUserDetailsService;
    private AuthenticationManager authenticationManager;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private UsersRepo usersRepo;
    private OtpService otpService;

    public AuthServiceImpl(AppUserDetailsService appUserDetailsService, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, UsersRepo usersRepo, OtpService otpService) {
        this.appUserDetailsService = appUserDetailsService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.usersRepo = usersRepo;
        this.otpService = otpService;
    }

    Logger LOGGER  = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Override
    public ResponseEntity<LoginResponseDto> authenticate(LoginRequestDto request) {
        try {
            String email = request.getEmail();
            String password = request.getPassword();
            System.out.println("INCOMIGN DATA " + request.getEmail() + " " + request.getPassword());
//            Users exisitingUser = usersRepo.findByEmail(request.getEmail()).orElse(null);
//            if (exisitingUser != null) {
//                if (exisitingUser.getBlocked() == true) {
//                    LoginResponseDto loginResponseDto = LoginResponseDto.builder()
//                            .subscribed(exisitingUser.getSubscribed())
//                            .registered(exisitingUser.getRegistered())
//                            .errorCode("404")
//                            .role(exisitingUser.getRoleUser().name())
//                            .message("User is blocked")
//                            .success(false)
//                            .email(exisitingUser.getEmail())
//                            .build();
//
//                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(loginResponseDto);
//                }
//            }
            authenticationManager
                    .authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    email, password)
                    );

            final UserDetails userDetails = appUserDetailsService
                    .loadUserByUsername(email);

            final String jwtToken = jwtUtil.generateToken(userDetails);

            ResponseCookie cookie = ResponseCookie.from("jwt", jwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("Strict")
                    .build();
            Users user = usersRepo
                    .findByEmail(userDetails.getUsername())
                    .orElseThrow(() ->
                            new UsernameNotFoundException("User not found"));

            LoginResponseDto loginResponseDto = LoginResponseDto.builder()
                    .success(true)
                    .message("Successfully logged in")
                    .email(user.getEmail())
                    .role(user.getRoleAuthorization().name())
                    .registered(user.getRegistered())
                    .subscribed(user.getSubscribed())
                    .token(jwtToken)
                    .build();

            return ResponseEntity
                    .ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken) // optional
                    .body(loginResponseDto);
        } catch (Exception e) {


            LoginResponseDto loginResponseDto = LoginResponseDto.builder()
                    .success(true)
                    .message("invalid username or password")
                    .errorCode(HttpStatus.UNAUTHORIZED.toString())
                    .build();

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(loginResponseDto);
        }
    }

    @Override
    public ResponseEntity<SignUpResponseDto> register(SignUpRequestDto request) {
        System.out.println("this is inside signup register" + request.toString());
        try {
            Optional<Users> existingUser = usersRepo.findByEmail(request.getEmail());
            System.out.println("the existing user is " + existingUser);
            if (existingUser.isEmpty() || !existingUser.get().getRegistered()) {
                SignUpResponseDto response = SignUpResponseDto.builder()
                        .success(true)
                        .message("user registered successfully")
                        .errorCode(HttpStatus.CREATED.toString())
                        .build();
                Users user = Users.builder()
                        .userId(UUID.randomUUID())
                        .email(request.getEmail())
                        .passwordHash(passwordEncoder.encode(request.getPassword()))
                        .username(request.getUsername())
                        .roleAuthorization(RoleTypeAuthorization.ROLE_USER)
                        .roleUser(RoleTypeUser.MEMBER)
                        .authProvider(AuthProvider.LOCAL)
                        .profilePictureUrl(request.getProfilePictureUrl())
                        .createdAt(new Date())
                        .updatedAt(new Date())
                        .registered(false)
                        .subscribed(false)
                        .build();
                usersRepo.save(user);
                return ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(response);
            } if (existingUser.get().getRegistered() && existingUser.get().getPasswordHash() == null) {
                SignUpResponseDto response = SignUpResponseDto.builder()
                        .success(true)
                        .message("user registered successfully")
                        .errorCode(HttpStatus.CREATED.toString())
                        .build();
                existingUser.get().setUpdatedAt(new Date());
                existingUser.get().setPasswordHash(passwordEncoder.encode(request.getPassword()));
                existingUser.get().setProfilePictureUrl(request.getProfilePictureUrl());
                existingUser.get().setUsername(request.getUsername());
                existingUser.get().setAuthProvider(AuthProvider.LOCAL);
                usersRepo.save(existingUser.get());
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                SignUpResponseDto response = SignUpResponseDto.builder()
                        .success(false)
                        .message("Username already exists")
                        .errorCode(HttpStatus.CONFLICT.toString())
                        .build();
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(response);
            }
        } catch (Exception e) {
            System.out.println("this is the error " + e.getMessage());
            SignUpResponseDto response = SignUpResponseDto.builder()
                    .success(false)
                    .message("Internal Server Error")
                    .errorCode(HttpStatus.INTERNAL_SERVER_ERROR.toString())
                    .build();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    @Override
    public ResponseEntity<ResponseDto> checkMail(String email) {
        LOGGER.info("checkMail with request {} " , email);
        try {
            Optional<Users> existingUser = usersRepo.findByEmail(email);


            if (existingUser.isEmpty()) {
                ResponseDto response = ResponseDto.builder()
                        .success(true)
                        .userExist(false)
                        .status("NEW")
                        .message("Email not registered. Please verify OTP to continue")
                        .code(String.valueOf(HttpStatus.OK.value()))
                        .build();

            System.out.println("THIS IS THE EMAIL " + email + response.toString());

                return otpService.sendOtp(email);


            } else {
                ResponseDto response = ResponseDto.builder()
                        .success(true)
                        .userExist(true)
                        .status("EXISTS")
                        .message("Email already registered. Proceed to login")
                        .code(String.valueOf(HttpStatus.OK.value()))
                        .build();
                return ResponseEntity.ok(response); // 200 OK
            }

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

}
