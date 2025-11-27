package com.library.auth.security;

import java.util.Date;
import java.util.Map;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.library.common.config.Config;
import com.library.common.exception.UnauthorizedException;

public class JwtTokenService {

    private static final String ISSUER = "LibraryNova_Backend";
    private static final String CLAIM_ROLE = "roleId";
    private static final String CLAIM_TYPE = "type";

    private final Algorithm algorithm;
    private final long accessExp;
    private final long refreshExp;
    private final long activationExp;
    private final long resetExp;

    public JwtTokenService() {
        String secret = Config.get("jwt.secret");
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("CRITICAL: jwt.secret no configurado.");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.accessExp = Long.parseLong(Config.get("jwt.access.expiration", "900000"));
        this.refreshExp = Long.parseLong(Config.get("jwt.refresh.expiration", "604800000"));
        this.activationExp = Long.parseLong(Config.get("jwt.activation.expiration", "3600000"));
        this.resetExp = Long.parseLong(Config.get("jwt.reset.expiration", "900000"));
    }

    public String generateAccessToken(long userId, long roleId) {
        return createBuilder(userId, accessExp)
                .withClaim(CLAIM_TYPE, "access")
                .withClaim(CLAIM_ROLE, roleId)
                .sign(algorithm);
    }

    public String generateRefreshToken(long userId) {
        return createBuilder(userId, refreshExp)
                .withClaim(CLAIM_TYPE, "refresh")
                .sign(algorithm);
    }

    public String generateActivationToken(long userId) {
        return createBuilder(userId, activationExp)
                .withClaim(CLAIM_TYPE, "activation")
                .sign(algorithm);
    }

    public String generatePasswordResetToken(long userId) {
        return createBuilder(userId, resetExp)
                .withClaim(CLAIM_TYPE, "reset")
                .sign(algorithm);
    }

    public long validateTokenAndGetUserId(String token) {
        DecodedJWT jwt = verify(token);
        return Long.parseLong(jwt.getSubject());
    }

    public Map<String, Object> extractAuthInfo(String token) {
        DecodedJWT jwt = verify(token);
        long userId = Long.parseLong(jwt.getSubject());
        Long roleId = jwt.getClaim(CLAIM_ROLE).isNull() ? -1L : jwt.getClaim(CLAIM_ROLE).asLong();
        return Map.of("userId", userId, "roleId", roleId);
    }

    private DecodedJWT verify(String token) {
        try {
            return JWT.require(algorithm)
                    .withIssuer(ISSUER)
                    .build()
                    .verify(token);
        } catch (TokenExpiredException e) {
            throw new UnauthorizedException("El token ha expirado.");
        } catch (JWTVerificationException e) {
            throw new UnauthorizedException("Token inválido.");
        }
    }

    private JWTCreator.Builder createBuilder(long userId, long expirationMs) {
        long now = System.currentTimeMillis();
        return JWT.create()
                .withSubject(String.valueOf(userId))
                .withIssuer(ISSUER)
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + expirationMs));
    }
}