package com.smartclinic.authuserservice.repository;

import com.smartclinic.authuserservice.model.DoctorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<DoctorProfile> findByUser_UserCode(String userCode);

    @EntityGraph(attributePaths = "user")
    Page<DoctorProfile> findBySpecializationIgnoreCase(String specialization, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "user")
    Page<DoctorProfile> findAll(Pageable pageable);
}