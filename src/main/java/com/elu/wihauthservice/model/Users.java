package com.elu.wihauthservice.model;


import com.elu.wihauthservice.model.enums.AuthProvider;
import com.elu.wihauthservice.model.enums.RoleTypeAuthorization;
import com.elu.wihauthservice.model.enums.RoleTypeUser;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@ToString
@Builder
@Document(collection = "Users")
public class Users {
    @Id
    private UUID userId;
    private String email;
    private String username;
    private String passwordHash;
    private RoleTypeAuthorization roleAuthorization;
    private RoleTypeUser roleUser;
    private AuthProvider  authProvider;
    private String oAuthProviderId;
    private String FcmToken;
    private String profilePictureUrl;
    private Boolean subscribed;
    private Boolean registered;
    private Date createdAt;
    private Date updatedAt;

    private Boolean blocked;
}
