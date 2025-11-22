package com.library.auth.dto.register;

public class RegisterResponse {
    public long userId;
    public String firstName;
    public String lastName;
    public String dni;
    public String email;
    public long roleId;
    public String profileImage;
    public boolean enabled;
    public boolean suspended;
    public boolean acceptedTerms;
    public boolean emailRecommendations;
}
