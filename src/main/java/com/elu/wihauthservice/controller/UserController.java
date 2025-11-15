package com.elu.wihauthservice.controller;

import com.elu.wihauthservice.dto.*;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.model.enums.RoleTypeAuthorization;
import com.elu.wihauthservice.model.enums.RoleTypeUser;
import com.elu.wihauthservice.repo.UsersRepo;
import org.apache.coyote.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/open-feign/user")
public class UserController {

    private UsersRepo usersRepo;
    private Logger logger = LoggerFactory.getLogger(UserController.class);

    public UserController(UsersRepo usersRepo) {
        this.usersRepo = usersRepo;
    }

    @PostMapping("/set-owner-status")
    public ResponseEntity<OpenFeignUserResponseDto> setOwnerStatus(@RequestBody UserRequestDto userRequestDto) {
        try {
            System.out.println("INSIDE SET OWNER STATUS");
            Users exisitingUser = usersRepo.findByEmail(userRequestDto.getEmail())
                    .orElse(null);
            if (exisitingUser != null) { // if the user is present
                exisitingUser.setRoleUser(RoleTypeUser.MANAGER);
                exisitingUser.setSubscribed(true);
                exisitingUser.setRegistered(true);
                usersRepo.save(exisitingUser);
                OpenFeignUserResponseDto responseDto = OpenFeignUserResponseDto.builder()
                        .userEmail(userRequestDto.getEmail())
                        .status(false)
                        .build();
                return ResponseEntity.status(HttpStatus.OK).body(responseDto);
            } else {
                OpenFeignUserResponseDto responseDto = OpenFeignUserResponseDto.builder()
                        .userEmail(userRequestDto.getEmail())
                        .status(true)
                        .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
            }
        } catch (Exception e) {
            OpenFeignUserResponseDto responseDto = OpenFeignUserResponseDto.builder()
                    .userEmail(userRequestDto.getEmail())
                    .status(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseDto);

        }
    }

    // I've renamed this to "/invite-users"
    // I've renamed this to "/invite-users"
    @PostMapping("/invite-users")
// It now accepts a List and returns a List
    public ResponseEntity<List<OpenFeignUserResponseDto>> inviteUsers(@RequestBody List<UserRequestDto> requests) {

        logger.info("Received request to invite {} users.", requests.size());

        List<OpenFeignUserResponseDto> responses = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        // Loop through each request in the list
        for (UserRequestDto request : requests) {
            String userEmail = request.getEmail(); // Store email for logging
            try {
                logger.info("Processing invite for user: {}", userEmail);
                Users exisitingUser = usersRepo.findByEmail(userEmail).orElse(null);

                if (exisitingUser != null) { // if the user is there
                    logger.info("User {} already exists. Updating registration status.", userEmail);
                    exisitingUser.setSubscribed(false);
                    exisitingUser.setRegistered(true);
                    usersRepo.save(exisitingUser);
                } else { // else make a new user
                    logger.info("User {} not found. Creating new user.", userEmail);
                    Users newUser = Users.builder()
                            .userId(UUID.randomUUID())
                            .email(userEmail)
                            .subscribed(false)
                            .registered(true)
                            .createdAt(new Date())
                            .updatedAt(new Date())
                            .roleUser(RoleTypeUser.MEMBER)
                            .roleAuthorization(RoleTypeAuthorization.ROLE_USER)
                            .build();
                    usersRepo.save(newUser);
                }

                // Add a success response for this user
                responses.add(OpenFeignUserResponseDto.builder()
                        .userEmail(userEmail)
                        .status(true)
                        .build());
                successCount++;
                logger.info("Successfully processed invite for {}.", userEmail);

            } catch (Exception e) {
                // Log the error with the exception message and stack trace
                logger.error("Failed to process invite for {}: {}", userEmail, e.getMessage(), e);

                // Add a failure response for this user
                responses.add(OpenFeignUserResponseDto.builder()
                        .userEmail(userEmail)
                        .status(false)
                        .build());
                failCount++;
            }
        }

        // Return the list of all responses
        logger.info("Finished processing invites. Success: {}, Failed: {}.", successCount, failCount);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/subscribe")
    public ResponseEntity<ResponseDto> subscribeUser(@RequestBody ChangeRoleDto request) {
        try {
            Users user = usersRepo.findByEmail(request.getEmail()).orElse(null);

            if (user == null) {
                ResponseDto response = ResponseDto.builder()
                        .code("404")
                        .message("User not found")
                        .status("FAILED")
                        .userExist(false)
                        .success(false)
                        .build();
                return ResponseEntity.status(404).body(response);
            }

            // ✅ Update user subscription and roles
            user.setSubscribed(true);
            user.setRoleUser(request.getRoleType());
            user.setRoleAuthorization(RoleTypeAuthorization.ROLE_USER);
            user.setUpdatedAt(new Date());
            usersRepo.save(user);

            // ✅ Success Response
            ResponseDto response = ResponseDto.builder()
                    .code("200")
                    .message("User subscribed successfully and assigned as Project Manager")
                    .status("SUCCESS")
                    .userExist(true)
                    .success(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ResponseDto response = ResponseDto.builder()
                    .code("500")
                    .message("Something went wrong: " + e.getMessage())
                    .status("ERROR")
                    .userExist(true)
                    .success(false)
                    .build();
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/register-user")
    public ResponseEntity<ResponseDto> registerUser(@RequestBody UserRequestDto request) {
        System.out.println("THIS IS INSIDE THE REGISTER USER " + request.toString());
        try {
            Users user = usersRepo.findByEmail(request.getEmail()).orElse(null);
            if (user != null) {
                user.setSubscribed(true);
                user.setRegistered(true);
                usersRepo.save(user);

                ResponseDto response = ResponseDto.builder()
                        .subscribed(true)
                        .registered(true)
                        .status("success")
                        .userExist(true)
                        .success(true)
                        .build();
                return ResponseEntity.ok(response);
            } else {
                ResponseDto response = ResponseDto.builder()
                        .subscribed(false)
                        .registered(false)
                        .status("no user found")
                        .userExist(false)
                        .success(false)
                        .build();
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            ResponseDto response = ResponseDto.builder()
                    .subscribed(false)
                    .registered(false)
                    .status("internal server error")
                    .userExist(false)
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/get-fcm-token")
    public ResponseEntity<GetFcmtokenResponseDto> getFcmTokenWithEmail(@RequestBody GetFcmtokenRequestDto request) {
        logger.info("GET FCM TOKEN WITH EMAIL " + request.getEmail());

        try {
            Users user = usersRepo.findByEmail(request.getEmail())
                    .orElseThrow(() -> new Exception("User not found"));
            logger.info("Get FCM TOKEN WITH EMAIL " + request.getEmail());
            logger.info("Get FCM TOKEN WITH EMAIL " + user.getEmail() + " " + user.getFcmToken());
            if (user.getFcmToken() == null) {
                GetFcmtokenResponseDto response = GetFcmtokenResponseDto.builder()
                        .email(user.getEmail())
                        .fcmToken(null)
                        .success(false)
                        .build();
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            GetFcmtokenResponseDto response = GetFcmtokenResponseDto.builder()
                    .success(true)
                    .fcmToken(user.getFcmToken())
                    .email(user.getEmail())
                    .build();
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            GetFcmtokenResponseDto response = GetFcmtokenResponseDto.builder()
                    .email(null)
                    .fcmToken(null)
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
