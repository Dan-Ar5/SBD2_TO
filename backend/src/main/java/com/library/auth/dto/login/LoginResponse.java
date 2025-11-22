package com.library.auth.dto.login;

import com.library.auth.dto.authenticated.AuthenticatedUser;

public class LoginResponse {
    public String accessToken;
    public String refreshToken;
    public AuthenticatedUser user;
}
