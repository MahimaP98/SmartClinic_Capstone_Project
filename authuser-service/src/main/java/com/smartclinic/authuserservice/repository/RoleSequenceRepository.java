package com.smartclinic.authuserservice.repository;

import com.smartclinic.authuserservice.model.Role;
import com.smartclinic.authuserservice.model.RoleSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoleSequenceRepository extends JpaRepository<RoleSequence, Role> {

    // Locks the row so two registrations never get the same number
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from RoleSequence s where s.role = :role")
    RoleSequence lockByRole(@Param("role") Role role);
}
