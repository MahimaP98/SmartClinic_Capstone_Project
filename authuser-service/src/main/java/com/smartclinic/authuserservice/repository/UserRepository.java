package com.smartclinic.authuserservice.repository;

import com.smartclinic.authuserservice.model.User;
import com.smartclinic.authuserservice.repository.UserRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
