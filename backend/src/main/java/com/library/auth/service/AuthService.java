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
import com.library.auth.repository.ActivationTokenRepository;
import com.library.auth.repository.PasswordResetTokenRepository;
import com.library.auth.repository.RevokedTokenRepository;
import com.library.auth.security.AuthMiddleware;
import com.library.auth.security.JWTUtil;
import com.library.auth.security.TokenFactory;
import com.library.auth.validation.activate.CompositeActivationValidator;
import com.library.auth.validation.activate.UserExistsValidator;
import com.library.auth.validation.activate.UserNotAlreadyEnabledValidator;
import com.library.auth.validation.login.CompositeLoginValidator;
import com.library.auth.validation.login.EmailExistsValidator;
import com.library.auth.validation.login.LoginValidator;
import com.library.auth.validation.login.PasswordCorrectValidator;
import com.library.auth.validation.login.UserEnabledValidator;
import com.library.auth.validation.register.CompositeRegistrationValidator;
import com.library.auth.validation.register.DniUniqueValidator;
import com.library.auth.validation.register.EmailUniqueValidator;
import com.library.auth.validation.register.PasswordLengthValidator;
import com.library.auth.validation.register.PasswordMatchValidator;
import com.library.auth.validation.register.TermsAcceptedValidator;
import com.library.common.config.Config;
import com.library.common.email.EmailService;
import com.library.common.email.EmailTemplateLoader;
import com.library.common.security.PasswordEncoder;
import com.library.users.model.User;
import com.library.users.model.UserBuilder;
import com.library.users.repository.UserRepository;
import com.sun.net.httpserver.HttpExchange;

public class AuthService {

    private final UserRepository userRepo = new UserRepository();
    private final ActivationTokenRepository activationRepo = new ActivationTokenRepository();
    private final PasswordResetTokenRepository resetRepo = new PasswordResetTokenRepository();
    private final RevokedTokenRepository revokedRepo = new RevokedTokenRepository();

    public RegisterResponse register(RegisterRequest req) {

        CompositeRegistrationValidator validator = new CompositeRegistrationValidator()
                .add(new TermsAcceptedValidator())
                .add(new EmailUniqueValidator())
                .add(new DniUniqueValidator())
                .add(new PasswordLengthValidator())
                .add(new PasswordMatchValidator());

        validator.validate(req);

        User u = UserBuilder.create()
                .firstName(req.firstName)
                .lastName(req.lastName)
                .dni(req.dni)
                .email(req.email)
                .password(PasswordEncoder.hashPassword(req.password))
                .roleId(3)
                .enabled(false)
                .suspended(false)
                .acceptedTerms(req.acceptedTerms)
                .emailRecommendations(req.emailRecommendations)
                .build();

        userRepo.save(u);

        String activationToken = TokenFactory.createActivationToken(u.getUserId());
        long expiresAt = System.currentTimeMillis()
                + Long.parseLong(Config.get("jwt.activation.expiration", "1800000"));
        activationRepo.saveToken(u.getUserId(), activationToken, expiresAt);

        String url = Config.get("frontend.activation.url") + "/" + activationToken;
        String template = EmailTemplateLoader.load("activation_email.html");

        template = EmailTemplateLoader.replace(template, "firstName", u.getFirstName());
        template = EmailTemplateLoader.replace(template, "activationUrl", url);

        EmailService.sendEmailAsync(
                u.getEmail(),
                "Activa tu cuenta",
                template);

        RegisterResponse resp = new RegisterResponse();
        resp.userId = u.getUserId();
        resp.firstName = u.getFirstName();
        resp.lastName = u.getLastName();
        resp.dni = u.getDni();
        resp.email = u.getEmail();
        resp.roleId = u.getRoleId();
        resp.profileImage = u.getProfileImage();
        resp.enabled = u.isEnabled();
        resp.suspended = u.isSuspended();
        resp.acceptedTerms = u.isAcceptedTerms();
        resp.emailRecommendations = u.isEmailRecommendations();

        return resp;
    }

    public void activate(ActivateRequest req) {
        long userId = JWTUtil.validateTokenAndGetUserId(req.token);

        CompositeActivationValidator validator = new CompositeActivationValidator()
                .add(new UserExistsValidator())
                .add(new UserNotAlreadyEnabledValidator());

        validator.validate(userId);

        if (!activationRepo.existsValid(req.token))
            throw new RuntimeException("Token inválido o expirado");

        User u = userRepo.findById(userId);
        u.setEnabled(true);
        userRepo.update(u);
        activationRepo.deleteByUserId(userId);
    }

    public void resendActivation(ResendActivationRequest req) {
        String email = req.email;
        User u = userRepo.findByEmail(email);
        if (u == null)
            throw new RuntimeException("Email no registrado");

        if (u.isEnabled())
            throw new RuntimeException("La cuenta ya está activada");

        activationRepo.deleteByUserId(u.getUserId());

        String activationToken = TokenFactory.createActivationToken(u.getUserId());
        long expiresAt = System.currentTimeMillis()
                + Long.parseLong(Config.get("jwt.activation.expiration", "1800000"));
        activationRepo.saveToken(u.getUserId(), activationToken, expiresAt);

        String url = Config.get("frontend.activation.url") + "/" + activationToken;
        String template = EmailTemplateLoader.load("activation_email.html");

        template = EmailTemplateLoader.replace(template, "firstName", u.getFirstName());
        template = EmailTemplateLoader.replace(template, "activationUrl", url);

        EmailService.sendEmailAsync(
                u.getEmail(),
                "Reenvío de activación de cuenta",
                template);
    }

    public LoginResponse login(LoginRequest req) {
        LoginValidator validator = new CompositeLoginValidator()
                .add(new EmailExistsValidator())
                .add(new PasswordCorrectValidator())
                .add(new UserEnabledValidator());

        validator.validate(req);

        User user = userRepo.findByEmail(req.email);

        AuthenticatedUser au = new AuthenticatedUser();
        au.userId = user.getUserId();
        au.firstName = user.getFirstName();
        au.lastName = user.getLastName();
        au.email = user.getEmail();
        au.dni = user.getDni();
        au.profileImage = user.getProfileImage();
        au.role = userRepo.findRoleNameById(user.getRoleId()).getName();

        LoginResponse resp = new LoginResponse();
        resp.accessToken = TokenFactory.createAccessToken(user.getUserId(), user.getRoleId());
        resp.refreshToken = TokenFactory.createRefreshToken(user.getUserId());
        resp.user = au;

        return resp;
    }

    public TokenRefreshResponse refreshToken(TokenRefreshRequest req) {
        if (req == null || req.refreshToken == null)
            throw new RuntimeException("Refresh token requerido");

        if (revokedRepo.isRevoked(req.refreshToken))
            throw new RuntimeException("Refresh token revocado");

        long userId = JWTUtil.validateTokenAndGetUserId(req.refreshToken);

        User user = userRepo.findById(userId);

        if (user == null)
            throw new RuntimeException("Usuario no encontrado");

        if (!user.isEnabled())
            throw new RuntimeException("Usuario no habilitado");

        if (user.isSuspended())
            throw new RuntimeException("Usuario suspendido");

        TokenRefreshResponse resp = new TokenRefreshResponse();
        resp.accessToken = TokenFactory.createAccessToken(userId, user.getRoleId());

        return resp;
    }

    public void logout(TokenRefreshRequest req) {
        if (req == null || req.refreshToken == null)
            throw new RuntimeException("Refresh token required");

        long userId = JWTUtil.validateTokenAndGetUserId(req.refreshToken);

        revokedRepo.revoke(req.refreshToken, userId);
    }

    public AuthenticatedUser getProfile(HttpExchange ex) {
        long userId = AuthMiddleware.requireAuth(ex);

        User user = userRepo.findById(userId);
        if (user == null)
            throw new RuntimeException("Usuario no encontrado");

        AuthenticatedUser au = new AuthenticatedUser();
        au.userId = user.getUserId();
        au.firstName = user.getFirstName();
        au.lastName = user.getLastName();
        au.email = user.getEmail();
        au.dni = user.getDni();
        au.profileImage = user.getProfileImage();
        au.role = userRepo.findRoleNameById(user.getRoleId()).getName();

        return au;
    }

    public AuthenticatedUser updateProfile(HttpExchange ex, UpdateProfileRequest req) {
        long userId = AuthMiddleware.requireAuth(ex);

        User user = userRepo.findById(userId);
        if (user == null)
            throw new RuntimeException("Usuario no encontrado");

        if (req.firstName != null)
            user.setFirstName(req.firstName);

        if (req.lastName != null)
            user.setLastName(req.lastName);

        if (req.dni != null)
            user.setDni(req.dni);

        if (req.email != null)
            user.setEmail(req.email);

        if (req.profileImage != null)
            user.setProfileImage(req.profileImage);

        userRepo.update(user);

        AuthenticatedUser au = new AuthenticatedUser();
        au.userId = user.getUserId();
        au.firstName = user.getFirstName();
        au.lastName = user.getLastName();
        au.email = user.getEmail();
        au.dni = user.getDni();
        au.profileImage = user.getProfileImage();

        return au;
    }

    public void changePassword(HttpExchange ex, ChangePasswordRequest req) {
        long userId = AuthMiddleware.requireAuth(ex);

        User user = userRepo.findById(userId);
        if (user == null)
            throw new RuntimeException("Usuario no encontrado");

        if (!PasswordEncoder.checkPassword(req.currentPassword, user.getPassword()))
            throw new RuntimeException("Contraseña actual incorrecta");

        if (req.newPassword == null || req.newPassword.length() < 6)
            throw new RuntimeException("La nueva contraseña debe tener al menos 6 caracteres");

        if (!req.newPassword.equals(req.confirmNewPassword))
            throw new RuntimeException("La nueva contraseña y su confirmación no coinciden");

        user.setPassword(PasswordEncoder.hashPassword(req.newPassword));
        userRepo.update(user);
    }

    public void requestPasswordReset(ResendResetRequest req) {
        String email = req.email;
        User u = userRepo.findByEmail(email);
        if (u == null)
            // throw new RuntimeException("Email no registrado");
            return;

        String token = TokenFactory.createPasswordResetToken(u.getUserId());
        long expiresAt = System.currentTimeMillis()
                + Long.parseLong(Config.get("jwt.reset.expiration", "900000"));

        resetRepo.saveToken(u.getUserId(), token, expiresAt);

        String url = Config.get("frontend.reset_password.url") + "/" + token;

        String html = EmailTemplateLoader.load("reset_password_email.html")
                .replace("{{firstName}}", u.getFirstName())
                .replace("{{resetUrl}}", url);

        EmailService.sendEmailAsync(u.getEmail(), "Restablecer contraseña", html);
    }

    public void confirmPasswordReset(ResetPasswordConfirmRequest req) {
        if (req.newPassword == null || req.newPassword.length() < 8)
            throw new RuntimeException("Contraseña inválida");

        if (!req.newPassword.equals(req.confirmNewPassword))
            throw new RuntimeException("Las contraseñas no coinciden");

        Long userId = resetRepo.findUserIdIfValid(req.token);

        if (userId == null)
            throw new RuntimeException("Token inválido o expirado");

        User u = userRepo.findById(userId);

        if (u == null)
            throw new RuntimeException("Usuario no encontrado");

        u.setPassword(PasswordEncoder.hashPassword(req.newPassword));
        userRepo.update(u);
    }
}
