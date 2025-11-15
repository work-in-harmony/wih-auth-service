package com.elu.wihauthservice.service;


import com.elu.wihauthservice.controller.dto.UpdateProfileRequest;
import com.elu.wihauthservice.controller.dto.UserProfileResponse;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.repo.UsersRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProfileService {

    private UsersRepo  usersRepo;
    private PasswordEncoder passwordEncoder;

    public ProfileService(UsersRepo usersRepo, PasswordEncoder passwordEncoder) {
        this.usersRepo = usersRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public UserProfileResponse getProfileByEmail(String email) {
        Optional<Users> userOpt = usersRepo.findByEmail(email);
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        Users user = userOpt.get();
        return UserProfileResponse.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .profilePictureUrl(user.getProfilePictureUrl())
                .build();
    }

    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        Users user = usersRepo.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            user.setUsername(request.getUsername().trim());
        }
        if (request.getAvatarUrl() != null && !request.getAvatarUrl().isBlank()) {
            user.setProfilePictureUrl(request.getAvatarUrl().trim());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        usersRepo.save(user);

        return UserProfileResponse.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .profilePictureUrl(user.getProfilePictureUrl())
                .build();
    }

}
