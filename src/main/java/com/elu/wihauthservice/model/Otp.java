package com.elu.wihauthservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Document(collection = "Otp")
public class Otp {

    @Id
    private UUID otpId;

    private UUID userId;
    private String email;
    private String otp;
    private Date createdAt;

}

