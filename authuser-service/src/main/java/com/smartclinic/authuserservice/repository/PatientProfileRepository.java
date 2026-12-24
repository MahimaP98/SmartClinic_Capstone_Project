package com.smartclinic.authuserservice.repository;

import com.smartclinic.authuserservice.model.PatientProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {
    @EntityGraph(attributePaths = "user")   // load the user in the same query
    Optional<PatientProfile> findByUser_UserCode(String userCode);
}
