package com.elu.wihauthservice.service;

import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.model.enums.AuthProvider;
import com.elu.wihauthservice.model.enums.RoleTypeAuthorization;
import com.elu.wihauthservice.model.enums.RoleTypeUser;
import com.elu.wihauthservice.repo.UsersRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
public class CustomOAuth2UserService extends OidcUserService {

    private UsersRepo usersRepo;

    public CustomOAuth2UserService(UsersRepo usersRepo) {
        this.usersRepo = usersRepo;
    }

    Logger LOGGER = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        return processOidcUser(userRequest, oidcUser);
    }

    private OidcUser processOidcUser(OidcUserRequest userRequest, OidcUser oidcUser) {
        String email = oidcUser.getEmail();
        String name = oidcUser.getFullName();
        String picture = oidcUser.getPicture();

        LOGGER.info("THIS IS INSIDE THE CUSTOM OIDC SERVICE - email: {}, name: {}, picture: {}", email, name, picture);

        // Your existing user processing logic here
        Users user = usersRepo.findByEmail(email)
                .orElseGet(() -> {
                    LOGGER.info("THE USER DOESN'T EXIST SO WE CREATE NEW USER");
                    Users newUser = Users.builder()
                            .userId(UUID.randomUUID())
                            .email(email)
                            .username(name != null ? name : email.split("@")[0])
                            .passwordHash("")
                            .roleAuthorization(RoleTypeAuthorization.ROLE_USER)
                            .roleUser(RoleTypeUser.MEMBER)
                            .authProvider(AuthProvider.GOOGLE)
                            .profilePictureUrl(picture)
                            .createdAt(new Date())
                            .updatedAt(new Date())
                            .build();
                    LOGGER.info("THIS IS THE NEW USER CREATED: {}", newUser);
                    return usersRepo.save(newUser);
                });

        LOGGER.info("USER AFTER SAVING TO DB: {}", user);

        // Update user if needed
        if (user.getAuthProvider() != AuthProvider.GOOGLE) {
            user.setAuthProvider(AuthProvider.GOOGLE);
            user.setProfilePictureUrl(picture);
            user.setUpdatedAt(new Date());
            usersRepo.save(user);
        }

        return oidcUser;
    }
}
