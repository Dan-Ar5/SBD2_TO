package com.library.auth.repository.password;

public interface IPasswordResetTokenRepository {
    void saveToken(long userId, String token, long expiresAtMs);

    Long findUserIdIfValid(String token);

    void markUsed(String token);
}