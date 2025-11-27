package com.library.auth.dto.register;

public class RegisterResponse {
    public Long userId;
    public String firstName;
    public String lastName;
    public String dni;
    public String email;
    public String role;
    public String profileImage;
    public boolean enabled;
    public boolean suspended;
    public boolean acceptedTerms;
    public boolean emailRecommendations;
}