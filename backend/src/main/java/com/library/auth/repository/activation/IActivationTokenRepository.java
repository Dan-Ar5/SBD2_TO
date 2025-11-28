package com.library.auth.repository.activation;

public interface IActivationTokenRepository {
    void saveToken(long userId, String token, long expiresAtMs);

    boolean existsValid(String token);

    void deleteByUserId(long userId);
}