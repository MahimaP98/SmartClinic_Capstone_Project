package com.smartclinic.authuserservice.repository;

import com.smartclinic.authuserservice.model.Role;
import com.smartclinic.authuserservice.model.RoleSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface RoleSequenceRepository extends JpaRepository<RoleSequence, Role> {

    @Lock(LockModeType.PESSIMISTIC_WRITE) // two users can't get the same number
    Optional<RoleSequence> findByRole(Role role);
}
