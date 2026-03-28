package com.teja.backend.repository;

import com.teja.backend.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    List<User> findAllByActiveTrue();

    Optional<User> findByUsernameAndActiveTrue(String username);

    Optional<User> findByUsernameAndRoleAndActiveTrue(String username, String role);

    Optional<User> findByEmailAndActiveTrue(String email);
}
