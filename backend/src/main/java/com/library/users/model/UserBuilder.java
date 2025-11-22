package com.library.users.model;

public class UserBuilder {
    private final User u;

    public UserBuilder() {
        u = new User();
    }

    public static UserBuilder create() {
        return new UserBuilder();
    }

    public UserBuilder firstName(String v) {
        u.setFirstName(v);
        return this;
    }

    public UserBuilder lastName(String v) {
        u.setLastName(v);
        return this;
    }

    public UserBuilder dni(String v) {
        u.setDni(v);
        return this;
    }

    public UserBuilder email(String v) {
        u.setEmail(v);
        return this;
    }

    public UserBuilder password(String v) {
        u.setPassword(v);
        return this;
    }

    public UserBuilder roleId(long v) {
        u.setRoleId(v);
        return this;
    }

    public UserBuilder enabled(boolean v) {
        u.setEnabled(v);
        return this;
    }

    public UserBuilder suspended(boolean v) {
        u.setSuspended(v);
        return this;
    }

    public UserBuilder acceptedTerms(boolean v) {
        u.setAcceptedTerms(v);
        return this;
    }

    public UserBuilder emailRecommendations(boolean v) {
        u.setEmailRecommendations(v);
        return this;
    }

    public User build() {
        return u;
    }
}
