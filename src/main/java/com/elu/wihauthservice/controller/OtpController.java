package com.elu.wihauthservice.controller;

import com.elu.wihauthservice.dto.ResponseDto;
import com.elu.wihauthservice.publisher.OtpPublisher;
import com.elu.wihauthservice.service.OtpService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class OtpController {

    private final OtpPublisher otpPublisher;
    private OtpService otpService;

//    @GetMapping("/auth/check-mail")
//    public ResponseEntity<ResponseDto> sendOtp(@RequestBody String email) {
//        try {
//            return otpService.sendOtp(email);
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().build();
//        }
//    }

    @GetMapping("/test/rabbit")
    public ResponseEntity<ResponseDto> testRabbit() {
        otpPublisher.sendEmail("muhammedelham@gmail.com", "123123");
        return ResponseEntity.ok().build();
    }
}
