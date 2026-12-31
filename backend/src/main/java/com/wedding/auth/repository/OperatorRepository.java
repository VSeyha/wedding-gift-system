package com.wedding.auth.repository;

import com.wedding.auth.entity.Operator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperatorRepository extends JpaRepository<Operator, Long> {
    Optional<Operator> findByUsername(String username);
    Optional<Operator> findByUsernameAndActiveTrue(String username);
    boolean existsByUsername(String username);
}
