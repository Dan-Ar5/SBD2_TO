package com.library.auth.security;

public class TokenFactory {
    public static String createActivationToken(long userId) {
        return JWTUtil.generateActivationToken(userId);
    }

    public static String createRefreshToken(long userId) {
        return JWTUtil.generateRefreshToken(userId);
    }

    public static String createAccessToken(long userId, long roleId) {
        return JWTUtil.generateAccessToken(userId, roleId);
    }

    public static String createPasswordResetToken(long userId) {
        return JWTUtil.generatePasswordResetToken(userId);
    }
}
