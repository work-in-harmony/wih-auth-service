package com.elu.wihauthservice.repo;

import com.elu.wihauthservice.model.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsersRepo extends MongoRepository<Users, UUID> {
    public Optional<Users> findByEmail(String email);

    Page<Users> findAll(Pageable pageable);
}
