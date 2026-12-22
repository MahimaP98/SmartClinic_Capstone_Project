package com.smartclinic.authuserservice.model;

public enum Role {
    PATIENT("PT"), DOCTOR("DR"), STAFF("ST");

    private final String prefix;

    Role(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix() {
        return prefix;
    }
}
