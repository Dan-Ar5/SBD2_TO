package com.library.auth.service;

import com.library.auth.dto.activate.ActivateRequest;
import com.library.auth.dto.activate.ResendActivationRequest;
import com.library.auth.dto.authenticated.AuthenticatedUser;
import com.library.auth.dto.login.LoginRequest;
import com.library.auth.dto.login.LoginResponse;
import com.library.auth.dto.password.ChangePasswordRequest;
import com.library.auth.dto.password.ResendResetRequest;
import com.library.auth.dto.password.ResetPasswordConfirmRequest;
import com.library.auth.dto.profile.UpdateProfileRequest;
import com.library.auth.dto.refresh.TokenRefreshRequest;
import com.library.auth.dto.refresh.TokenRefreshResponse;
import com.library.auth.dto.register.RegisterRequest;
import com.library.auth.dto.register.RegisterResponse;
import com.library.auth.repository.activation.IActivationTokenRepository;
import com.library.auth.repository.password.IPasswordResetTokenRepository;
import com.library.auth.repository.revoked.IRevokedTokenRepository;
import com.library.auth.security.JwtTokenService;
import com.library.auth.validation.activate.CompositeActivationValidator;
import com.library.auth.validation.login.CompositeLoginValidator;
import com.library.auth.validation.password.CompositeChangePasswordValidator;
import com.library.auth.validation.password.CompositeResetPasswordConfirmValidator;
import com.library.auth.validation.profile.CompositeProfileUpdateValidator;
import com.library.auth.validation.register.CompositeRegistrationValidator;
import com.library.common.config.Config;
import com.library.common.email.EmailService;
import com.library.common.email.EmailTemplateLoader;
import com.library.common.exception.BadRequestException;
import com.library.common.exception.ForbiddenException;
import com.library.common.exception.ResourceNotFoundException;
import com.library.common.exception.UnauthorizedException;
import com.library.common.security.PasswordEncoder;
import com.library.common.storage.ImageService;
import com.library.users.model.Role;
import com.library.users.model.User;
import com.library.users.model.UserBuilder;
import com.library.users.repository.IUserRepository;

public class AuthService {
    private final IUserRepository userRepo;
    private final IActivationTokenRepository activationRepo;
    private final IPasswordResetTokenRepository resetRepo;
    private final IRevokedTokenRepository revokedRepo;
    private final JwtTokenService jwtTokenService;
    private final ImageService imageService;

    public AuthService(
            IUserRepository userRepo,
            IActivationTokenRepository activationRepo,
            IPasswordResetTokenRepository resetRepo,
            IRevokedTokenRepository revokedRepo,
            JwtTokenService jwtTokenService,
            ImageService imageService) {
        this.userRepo = userRepo;
        this.activationRepo = activationRepo;
        this.resetRepo = resetRepo;
        this.revokedRepo = revokedRepo;
        this.jwtTokenService = jwtTokenService;
        this.imageService = imageService;
    }

    public RegisterResponse register(RegisterRequest req) {
        new CompositeRegistrationValidator(userRepo).validate(req);

        User u = UserBuilder.create()
                .firstName(req.firstName)
                .lastName(req.lastName)
                .dni(req.dni)
                .email(req.email)
                .password(PasswordEncoder.hashPassword(req.password))
                .role(Role.USER)
                .enabled(false)
                .suspended(false)
                .acceptedTerms(req.acceptedTerms)
                .emailRecommendations(req.emailRecommendations)
                .build();

        userRepo.save(u);
        sendActivationEmail(u);

        return mapToRegisterResponse(u);
    }

    public void activate(ActivateRequest req) {
        long userId = jwtTokenService.validateTokenAndGetUserId(req.token);

        new CompositeActivationValidator(userRepo).validate(userId);

        if (!activationRepo.existsValid(req.token)) {
            throw new BadRequestException("El enlace de activación es inválido o ha expirado.");
        }

        User u = userRepo.findById(userId);
        u.setEnabled(true);
        userRepo.update(u);
        activationRepo.deleteByUserId(userId);
    }

    public void resendActivation(ResendActivationRequest req) {
        User u = userRepo.findByEmail(req.email);

        if (u == null)
            throw new ResourceNotFoundException("El correo no se encuentra registrado.");
        if (u.isEnabled())
            throw new BadRequestException("La cuenta ya se encuentra activa.");

        activationRepo.deleteByUserId(u.getUserId());
        sendActivationEmail(u);
    }

    public LoginResponse login(LoginRequest req) {
        new CompositeLoginValidator(userRepo).validate(req);

        User user = userRepo.findByEmail(req.email);

        return buildLoginResponse(user);
    }

    public TokenRefreshResponse refreshToken(TokenRefreshRequest req) {
        if (req == null || req.refreshToken == null)
            throw new BadRequestException("Token requerido.");

        if (revokedRepo.isRevoked(req.refreshToken)) {
            throw new UnauthorizedException("El token ha sido revocado. Inicie sesión nuevamente.");
        }

        long userId = jwtTokenService.validateTokenAndGetUserId(req.refreshToken);
        User user = userRepo.findById(userId);

        if (user == null || !user.isEnabled()) {
            throw new UnauthorizedException("Usuario no válido.");
        }

        if (user.isSuspended()) {
            throw new ForbiddenException("Su cuenta está suspendida. Contacte al administrador.");
        }

        TokenRefreshResponse resp = new TokenRefreshResponse();
        resp.accessToken = jwtTokenService.generateAccessToken(userId, user.getRoleId());
        return resp;
    }

    public void logout(TokenRefreshRequest req) {
        if (req == null || req.refreshToken == null)
            return;
        try {
            long userId = jwtTokenService.validateTokenAndGetUserId(req.refreshToken);
            revokedRepo.revoke(req.refreshToken, userId);
        } catch (Exception ignored) {
        }
    }

    public AuthenticatedUser getProfile(long userId) {
        User user = userRepo.findById(userId);
        if (user == null)
            throw new ResourceNotFoundException("Usuario no encontrado.");
        return mapToAuthenticatedUser(user);
    }

    public AuthenticatedUser updateProfile(long userId, UpdateProfileRequest req) {
        User user = userRepo.findById(userId);
        if (user == null)
            throw new ResourceNotFoundException("Usuario no encontrado.");

        new CompositeProfileUpdateValidator(userRepo, userId).validate(req);

        boolean changed = applyProfileUpdates(user, req);

        if (changed) {
            userRepo.update(user);
        }
        return mapToAuthenticatedUser(user);
    }

    public void changePassword(long userId, ChangePasswordRequest req) {
        new CompositeChangePasswordValidator().validate(req);

        User user = userRepo.findById(userId);
        if (user == null)
            throw new ResourceNotFoundException("Usuario no encontrado.");

        if (!PasswordEncoder.checkPassword(req.currentPassword, user.getPassword())) {
            throw new BadRequestException("La contraseña actual es incorrecta.");
        }

        user.setPassword(PasswordEncoder.hashPassword(req.newPassword));
        userRepo.update(user);
    }

    public void requestPasswordReset(ResendResetRequest req) {
        User u = userRepo.findByEmail(req.email);
        if (u == null)
            return;

        String token = jwtTokenService.generatePasswordResetToken(u.getUserId());
        long expiresAt = System.currentTimeMillis() + Long.parseLong(Config.get("jwt.reset.expiration", "900000"));

        resetRepo.saveToken(u.getUserId(), token, expiresAt);
        sendResetEmail(u, token);
    }

    public void confirmPasswordReset(ResetPasswordConfirmRequest req) {
        new CompositeResetPasswordConfirmValidator().validate(req);

        Long userId = resetRepo.findUserIdIfValid(req.token);
        if (userId == null)
            throw new BadRequestException("El enlace es inválido o ha expirado.");

        User u = userRepo.findById(userId);
        if (u != null) {
            u.setPassword(PasswordEncoder.hashPassword(req.newPassword));
            userRepo.update(u);
            resetRepo.markUsed(req.token);
        }
    }

    private void sendActivationEmail(User u) {
        String token = jwtTokenService.generateActivationToken(u.getUserId());
        activationRepo.saveToken(u.getUserId(), token, System.currentTimeMillis() + 1800000);

        String url = Config.get("frontend.activation.url") + "?token=" + token;
        String template = EmailTemplateLoader.load("activation_email.html");

        if (template != null) {
            template = EmailTemplateLoader.replace(template, "firstName", u.getFirstName());
            template = EmailTemplateLoader.replace(template, "activationUrl", url);
            EmailService.sendEmailAsync(u.getEmail(), "Activa tu cuenta", template);
        }
    }

    private void sendResetEmail(User u, String token) {
        String url = Config.get("frontend.reset.url") + "?token=" + token;
        String template = EmailTemplateLoader.load("reset_password_email.html");

        if (template != null) {
            template = EmailTemplateLoader.replace(template, "firstName", u.getFirstName());
            template = EmailTemplateLoader.replace(template, "resetUrl", url);
            EmailService.sendEmailAsync(u.getEmail(), "Restablecer contraseña", template);
        }
    }

    private LoginResponse buildLoginResponse(User user) {
        LoginResponse resp = new LoginResponse();
        resp.user = mapToAuthenticatedUser(user);
        resp.accessToken = jwtTokenService.generateAccessToken(user.getUserId(), user.getRoleId());
        resp.refreshToken = jwtTokenService.generateRefreshToken(user.getUserId());
        return resp;
    }

    private AuthenticatedUser mapToAuthenticatedUser(User user) {
        AuthenticatedUser au = new AuthenticatedUser();
        au.userId = user.getUserId();
        au.firstName = user.getFirstName();
        au.lastName = user.getLastName();
        au.email = user.getEmail();
        au.dni = user.getDni();
        au.profileImage = user.getProfileImage();
        au.role = Role.fromRoleId(user.getRoleId()).getRole();
        return au;
    }

    private RegisterResponse mapToRegisterResponse(User u) {
        RegisterResponse resp = new RegisterResponse();
        resp.userId = u.getUserId();
        resp.email = u.getEmail();
        resp.firstName = u.getFirstName();
        resp.lastName = u.getLastName();
        resp.dni = u.getDni();
        resp.profileImage = u.getProfileImage();
        resp.role = Role.fromRoleId(u.getRoleId()).getRole();
        resp.enabled = u.isEnabled();
        resp.suspended = u.isSuspended();
        resp.acceptedTerms = u.isAcceptedTerms();
        resp.emailRecommendations = u.isEmailRecommendations();
        return resp;
    }

    private boolean applyProfileUpdates(User user, UpdateProfileRequest req) {
        boolean changed = false;
        if (req.firstName != null && !req.firstName.equals(user.getFirstName())) {
            user.setFirstName(req.firstName);
            changed = true;
        }
        if (req.lastName != null && !req.lastName.equals(user.getLastName())) {
            user.setLastName(req.lastName);
            changed = true;
        }
        if (req.email != null && !req.email.equals(user.getEmail())) {
            user.setEmail(req.email);
            changed = true;
        }
        if (req.dni != null && !req.dni.equals(user.getDni())) {
            user.setDni(req.dni);
            changed = true;
        }
        if (req.profileImage != null) {
            if (req.profileImage.isEmpty()) {
                if (user.getProfileImage() != null) {
                    imageService.delete(user.getProfileImage());
                    user.setProfileImage(null);
                    changed = true;
                }
            }
            else if (!req.profileImage.equals(user.getProfileImage())) {
                if (user.getProfileImage() != null) {
                    imageService.delete(user.getProfileImage());
                }

                String path = imageService.save(req.profileImage, "profiles");
                user.setProfileImage(path);
                changed = true;
            }
        }
        return changed;
    }
}