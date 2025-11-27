package com.library.auth.repository.revoked;

public interface IRevokedTokenRepository {
    void revoke(String token, long userId);

    boolean isRevoked(String token);
}