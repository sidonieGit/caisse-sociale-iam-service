package com.caisse.qasalocu.security_service.repository;

import com.caisse.qasalocu.security_service.model.Actionnaire;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface ActionnaireRepository extends MongoRepository<Actionnaire, String> {
    boolean existsByEmail(String email);
    Optional<Actionnaire> findByEmail(String email);
}