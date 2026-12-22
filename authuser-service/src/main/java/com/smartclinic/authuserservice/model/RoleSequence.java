package com.smartclinic.authuserservice.model;

import jakarta.persistence.*;

@Entity
@Table(name = "role_sequence")
public class RoleSequence {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Role role;

    @Column(name = "last_number", nullable = false)
    private long lastNumber;

    public RoleSequence() {}

    public RoleSequence(Role role) {
        this.role = role;
    }

    public long next() {
        return ++lastNumber;
    }
}
