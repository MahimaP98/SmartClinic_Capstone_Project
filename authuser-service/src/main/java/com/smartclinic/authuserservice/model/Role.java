package com.smartclinic.authuserservice.model;

public enum Role {
    PATIENT("PAT"), DOCTOR("DOC"), STAFF("STF");

    private final String prefix;

    Role(String prefix) {
        this.prefix = prefix;
    }

    public String userCode(Long id) {
        return String.format("%s%04d", prefix, id);
    }
}
