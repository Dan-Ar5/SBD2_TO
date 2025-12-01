package com.library.users.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.library.auth.repository.password.IPasswordResetTokenRepository;
import com.library.auth.security.JwtTokenService;
import com.library.common.config.Config;
import com.library.common.dto.PaginatedResponse;
import com.library.common.email.EmailService;
import com.library.common.email.EmailTemplateLoader;
import com.library.common.exception.ForbiddenException;
import com.library.common.exception.ResourceNotFoundException;
import com.library.common.security.PasswordEncoder;
import com.library.users.dto.AdminCreateUserRequest;
import com.library.users.dto.ChangeRoleRequest;
import com.library.users.dto.ChangeStatusRequest;
import com.library.users.dto.UserFilterRequest;
import com.library.users.dto.UserHistoryResponse;
import com.library.users.dto.UserResponse;
import com.library.users.model.Role;
import com.library.users.model.User;
import com.library.users.model.UserBuilder;
import com.library.users.repository.IUserRepository;
import com.library.users.validation.admin.CompositeAdminCreateUserValidator;
import com.library.users.validation.role.CompositeChangeRoleValidator;
import com.library.users.validation.status.CompositeChangeStatusValidator;

public class UserService {

    private final IUserRepository userRepo;
    // private final ISuspensionRepository suspensionRepo;
    // private final ILoanRepository loanRepo;
    private final IPasswordResetTokenRepository resetRepo;
    private final JwtTokenService jwtTokenService;

    public UserService(IUserRepository userRepo, IPasswordResetTokenRepository resetRepo, JwtTokenService jwtTokenService) {
        this.userRepo = userRepo;
        this.resetRepo = resetRepo;
        this.jwtTokenService = jwtTokenService;
        // this.suspensionRepo = suspensionRepo;
        // this.loanRepo = loanRepo;
    }

    public PaginatedResponse<UserResponse> getAllUsers(UserFilterRequest req) {
        List<User> users = userRepo.findAll(
                req.getOffset(),
                req.size,
                req.sortBy,
                req.sortDir,
                req.search);

        long total = userRepo.countAll(req.search);

        List<UserResponse> responses = users.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(
                responses,
                req.page,
                req.size,
                total,
                req.sortBy,
                req.sortDir);
    }

    public UserResponse getUserById(long id) {
        User user = userRepo.findById(id);
        if (user == null) {
            throw new ResourceNotFoundException("Usuario no encontrado ID: " + id);
        }
        return mapToResponse(user);
    }

    public UserHistoryResponse getUserHistory(long requesterId, long targetUserId, boolean isAdmin) {
        if (!isAdmin && requesterId != targetUserId) {
            throw new ForbiddenException("No tienes permiso para ver el historial de otro usuario.");
        }

        User target = userRepo.findById(targetUserId);
        if (target == null) {
            throw new ResourceNotFoundException("Usuario no encontrado.");
        }

        // var loans = loanRepo.findByUserId(targetUserId);
        // var suspensions = suspensionRepo.findByUserId(targetUserId);

        UserHistoryResponse resp = new UserHistoryResponse();
        resp.user = mapToResponse(target);
        // resp.loans = loans;
        // resp.suspensions = suspensions;

        return resp;
    }

    public void createUserByAdmin(AdminCreateUserRequest req) {
        new CompositeAdminCreateUserValidator(userRepo).validate(req);

        String tempPassword = UUID.randomUUID().toString();

        User u = UserBuilder.create()
                .firstName(req.firstName)
                .lastName(req.lastName)
                .dni(req.dni)
                .email(req.email)
                .password(PasswordEncoder.hashPassword(tempPassword))
                .roleId(req.roleId)
                .enabled(true)
                .acceptedTerms(true)
                .build();

        userRepo.save(u);

        sendInvitationEmail(u);
    }

    public void changeRole(long adminId, long targetUserId, ChangeRoleRequest req) {
        new CompositeChangeRoleValidator(adminId, targetUserId).validate(req);

        User target = userRepo.findById(targetUserId);
        if (target == null) {
            throw new ResourceNotFoundException("Usuario no encontrado.");
        }

        Role newRole = Role.valueOf(req.role.toUpperCase());
        target.setRoleId(newRole.getRoleId());
        userRepo.update(target);
    }

    public void changeStatus(long adminId, long targetUserId, ChangeStatusRequest req) {
        new CompositeChangeStatusValidator(adminId, targetUserId).validate(req);

        User target = userRepo.findById(targetUserId);
        if (target == null) {
            throw new ResourceNotFoundException("Usuario no encontrado.");
        }

        if (Boolean.TRUE.equals(req.suspended)) {
            LocalDateTime start = LocalDateTime.now();
            LocalDateTime end = null;

            if (req.endDate != null && !req.endDate.isBlank()) {
                end = LocalDateTime.parse(req.endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            }

            // suspensionRepo.save(targetUserId, adminId, req.reason, start, end);

            // DateTimeFormatter printFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            // String startStr = start.format(printFmt);
            // String endStr = (end != null) ? end.format(printFmt) : "Indefinido (Hasta nuevo aviso)";

            // notificationService.notifySuspension(target, req.reason, startStr, endStr);
        }
        else if (Boolean.FALSE.equals(req.suspended)) {
            target.setStrikes(0);
        }

        if (req.suspended != null)
            target.setSuspended(req.suspended);

        userRepo.update(target);
    }

    private void sendInvitationEmail(User u) {
        try {
            String token = jwtTokenService.generatePasswordResetToken(u.getUserId());
            long expiresAt = System.currentTimeMillis()
                    + Long.parseLong(Config.get("jwt.reset.expiration", "86400000"));

            resetRepo.saveToken(u.getUserId(), token, expiresAt);
            String url = Config.get("frontend.reset.url") + "/" + token;

            String template = EmailTemplateLoader.load("invitation_email.html");

            if (template != null) {
                template = EmailTemplateLoader.replace(template, "firstName", u.getFirstName());
                template = EmailTemplateLoader.replace(template, "actionUrl", url);

                EmailService.sendEmailAsync(
                        u.getEmail(),
                        "Bienvenido a Biblioteca Nova - Configura tu cuenta",
                        template);
            }
        } catch (Exception e) {
            System.err.println("Error enviando invitación a " + u.getEmail() + ": " + e.getMessage());
        }
    }

    private UserResponse mapToResponse(User u) {
        UserResponse res = new UserResponse();
        res.userId = u.getUserId();
        res.firstName = u.getFirstName();
        res.lastName = u.getLastName();
        res.email = u.getEmail();
        res.dni = u.getDni();
        res.role = Role.fromRoleId(u.getRoleId()).name();
        res.enabled = u.isEnabled();
        res.suspended = u.isSuspended();
        return res;
    }
}