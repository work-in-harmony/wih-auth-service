package com.elu.wihauthservice.repo;

import com.elu.wihauthservice.model.Otp;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface OtpRepo extends MongoRepository<Otp, UUID> {
    Optional<Otp> findByEmail(String email);
}
