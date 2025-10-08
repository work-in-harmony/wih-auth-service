package com.elu.wihauthservice.service;

import com.elu.wihauthservice.dto.ResponseDto;
import com.elu.wihauthservice.model.Otp;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.publisher.OtpPublisher;
import com.elu.wihauthservice.repo.OtpRepo;
import com.elu.wihauthservice.repo.UsersRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;


@Service
public class OtpServiceImpls implements OtpService {

    private final OtpPublisher otpPublisher;
    private UsersRepo usersRepo;
    private OtpRepo otpRepo;

    public OtpServiceImpls(OtpPublisher otpPublisher, UsersRepo usersRepo, OtpRepo otpRepo) {
        this.otpPublisher = otpPublisher;
        this.usersRepo = usersRepo;
        this.otpRepo = otpRepo;
    }

    Logger LOGGER = LoggerFactory.getLogger(OtpServiceImpls.class);

    @Override
    public ResponseEntity<ResponseDto> sendOtp(String email) {
        try {
            String otp = otpGenerator();
            LOGGER.info("Sending OTP email to {} with otp {}", email, otp);
            Optional<Users> userOpt = usersRepo.findByEmail(email);
            UUID userId = userOpt.map(Users::getUserId).orElse(null);

            Otp checkIfOtpIsThere = otpRepo.findByEmail(email).orElse(null);
            if (checkIfOtpIsThere != null) {
                // ✅ Update existing OTP
                checkIfOtpIsThere.setOtp(otp);
                checkIfOtpIsThere.setCreatedAt(new Date());
                otpRepo.save(checkIfOtpIsThere);
            } else {
                // ✅ Create new OTP
                Otp otpEntity = Otp.builder()
                        .otpId(UUID.randomUUID())
                        .otp(otp)
                        .createdAt(new Date())
                        .email(email)
                        .userId(userId) // null if new user
                        .build();
                otpRepo.save(otpEntity);
            }

// send mail always (whether updated or created)
            otpPublisher.sendEmail(email, otp);

            ResponseDto responseDto = ResponseDto.builder()
                    .message("OTP sent successfully")
                    .userExist(userId != null)
                    .status("success")
                    .code("200")
                    .success(true)
                    .build();

            return ResponseEntity.ok(responseDto);

//            ResponseDto responseDto = ResponseDto.builder()
//                    .message("Email sent successfully")
//                    .userExist(false)
//                    .status("success")
//                    .code("200")
//                    .success(true)
//                    .build();
//            return ResponseEntity
//                    .status(HttpStatus.OK)
//                    .body(responseDto);

        } catch (Exception e) {
            ResponseDto responseDto = ResponseDto.builder()
                    .message("internal error")
                    .userExist(false)
                    .status("failed")
                    .code("401")
                    .success(false)
                    .build();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(responseDto);
        }
    }

    @Override
    public ResponseEntity<ResponseDto> verifyOtp(String otp, String email) {
        try {
            Otp checkOtp = otpRepo.findByEmail(email).orElse(null);

            if (checkOtp == null) {
                return buildResponse(
                        HttpStatus.NOT_FOUND,
                        "404",
                        "No OTP request found for this email",
                        "NOT_FOUND",
                        false,
                        false
                );
            }

            // Expiration check (5 min)
            long expiryTime = 5 * 60 * 1000;
            boolean isExpired = (System.currentTimeMillis() - checkOtp.getCreatedAt().getTime()) > expiryTime;

            if (isExpired) {
                return buildResponse(
                        HttpStatus.GONE,
                        "410",
                        "OTP has expired, please request a new one",
                        "EXPIRED",
                        false,
                        true
                );
            }

            // OTP Match
            if (checkOtp.getOtp().equals(otp) && checkOtp.getEmail().equals(email)) {

                otpRepo.delete(checkOtp);

                return buildResponse(
                        HttpStatus.OK,
                        "200",
                        "OTP verified successfully",
                        "VERIFIED",
                        true,
                        true
                );
            }

            // Invalid OTP
            return buildResponse(
                    HttpStatus.UNAUTHORIZED,
                    "401",
                    "Invalid OTP",
                    "INVALID",
                    false,
                    true
            );

        } catch (Exception e) {
            return buildResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "500",
                    "Internal server error: " + e.getMessage(),
                    "ERROR",
                    false,
                    false
            );
        }
    }



    private ResponseEntity<ResponseDto> buildResponse(
            HttpStatus status,
            String code,
            String message,
            String state,
            boolean success,
            boolean userExist
    ) {
        ResponseDto response = ResponseDto.builder()
                .code(code)
                .message(message)
                .status(state)
                .success(success)
                .userExist(userExist)
                .build();
        return ResponseEntity.status(status).body(response);
    }

    private static String otpGenerator() {
        Random random = new Random();
        int otp  = 100000 +  random.nextInt(900000);
        return String.valueOf(otp);
    }
}
