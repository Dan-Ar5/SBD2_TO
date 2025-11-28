package com.library.users.model;

import java.time.LocalDateTime;

public class UserBuilder {
    private final User user;

    public UserBuilder() {
        this.user = new User();
    }

    public static UserBuilder create() {
        return new UserBuilder();
    }

    public UserBuilder userId(long userId) {
        user.setUserId(userId);
        return this;
    }

    public UserBuilder firstName(String firstName) {
        user.setFirstName(firstName);
        return this;
    }

    public UserBuilder lastName(String lastName) {
        user.setLastName(lastName);
        return this;
    }

    public UserBuilder dni(String dni) {
        user.setDni(dni);
        return this;
    }

    public UserBuilder email(String email) {
        user.setEmail(email);
        return this;
    }

    public UserBuilder password(String password) {
        user.setPassword(password);
        return this;
    }

    public UserBuilder roleId(long roleId) {
        user.setRoleId(roleId);
        return this;
    }

    public UserBuilder role(Role role) {
        user.setRoleId(role.getRoleId());
        return this;
    }

    public UserBuilder profileImage(String profileImage) {
        user.setProfileImage(profileImage);
        return this;
    }

    public UserBuilder enabled(boolean enabled) {
        user.setEnabled(enabled);
        return this;
    }

    public UserBuilder suspended(boolean suspended) {
        user.setSuspended(suspended);
        return this;
    }

    public UserBuilder strikes(int strikes) {
        user.setStrikes(strikes);
        return this;
    }

    public UserBuilder acceptedTerms(boolean acceptedTerms) {
        user.setAcceptedTerms(acceptedTerms);
        return this;
    }

    public UserBuilder emailRecommendations(boolean emailRecommendations) {
        user.setEmailRecommendations(emailRecommendations);
        return this;
    }

    public UserBuilder createdAt(LocalDateTime createdAt) {
        user.setCreatedAt(createdAt);
        return this;
    }

    public UserBuilder updatedAt(LocalDateTime updatedAt) {
        user.setUpdatedAt(updatedAt);
        return this;
    }

    public User build() {
        return user;
    }
}