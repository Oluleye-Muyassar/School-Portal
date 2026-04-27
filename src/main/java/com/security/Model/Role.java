package com.security.Model;

public enum Role {
    STUDENT,
    TEACHER,
    ADMIN;

    public String getRoleWithPrefix() {
        return "ROLE_" + this.name();
    }

    private int getLevel() {
        return switch (this) {
            case STUDENT -> 1;
            case TEACHER -> 2;
            case ADMIN -> 3;
        };
    }

    public boolean hasAuthorityOver(Role other) {
        return this.getLevel() > other.getLevel();
    }

}
