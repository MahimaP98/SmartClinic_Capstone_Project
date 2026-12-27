package com.smartclinic.authuserservice.repository;

import com.smartclinic.authuserservice.model.Role;
import com.smartclinic.authuserservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    Optional<User> findByUserCode(String userCode);
}
