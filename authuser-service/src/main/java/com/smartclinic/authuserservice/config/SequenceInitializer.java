package com.smartclinic.authuserservice.config;

import com.smartclinic.authuserservice.model.Role;
import com.smartclinic.authuserservice.model.RoleSequence;
import com.smartclinic.authuserservice.repository.RoleSequenceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class SequenceInitializer implements CommandLineRunner {

    private final RoleSequenceRepository repository;

    public SequenceInitializer(RoleSequenceRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        for (Role role : Role.values()) {
            if (!repository.existsById(role)) {
                repository.save(new RoleSequence(role));
            }
        }
    }
}
