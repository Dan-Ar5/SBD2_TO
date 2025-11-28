package com.library.users.service;

import java.util.List;
import java.util.stream.Collectors;

import com.library.common.dto.PaginatedResponse;
import com.library.common.exception.BadRequestException;
import com.library.common.exception.ForbiddenException;
import com.library.common.exception.ResourceNotFoundException;
import com.library.loans.repository.ILoanRepository;
import com.library.users.dto.ChangeRoleRequest;
import com.library.users.dto.ChangeStatusRequest;
import com.library.users.dto.UserFilterRequest;
import com.library.users.dto.UserHistoryResponse;
import com.library.users.dto.UserResponse;
import com.library.users.model.Role;
import com.library.users.model.User;
import com.library.users.repository.ISuspensionRepository;
import com.library.users.repository.IUserRepository;

public class UserService {

    private final IUserRepository userRepo;
    private final ILoanRepository loanRepo;
    private final ISuspensionRepository suspensionRepo;

    public UserService(IUserRepository userRepo, ILoanRepository loanRepo, ISuspensionRepository suspensionRepo) {
        this.userRepo = userRepo;
        this.loanRepo = loanRepo;
        this.suspensionRepo = suspensionRepo;
    }

    public PaginatedResponse<UserResponse> getAllUsers(UserFilterRequest req) {
        List<User> users = userRepo.findAll(
                req.getOffset(),
                req.size,
                req.sortBy,
                req.sortDir,
                req.search
        );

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
        if (target == null) throw new ResourceNotFoundException("Usuario no encontrado.");

        // Obtenemos datos de los otros repositorios
        var loans = loanRepo.findByUserId(targetUserId);
        var suspensions = suspensionRepo.findByUserId(targetUserId);

        UserHistoryResponse resp = new UserHistoryResponse();
        resp.user = mapToResponse(target);
        resp.loans = loans;
        resp.suspensions = suspensions;

        return resp;
    }

    public void changeRole(long adminId, long targetUserId, ChangeRoleRequest req) {
        if (adminId == targetUserId) {
            throw new BadRequestException("No puedes cambiar tu propio rol.");
        }

        User target = userRepo.findById(targetUserId);
        if (target == null)
            throw new ResourceNotFoundException("Usuario no encontrado.");

        try {
            Role newRole = Role.valueOf(req.role.toUpperCase());
            target.setRoleId(newRole.getRoleId());
            userRepo.update(target);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Rol inválido. Valores permitidos: ADMIN, USER.");
        }
    }

    public void changeStatus(long adminId, long targetUserId, ChangeStatusRequest req) {
        if (adminId == targetUserId) {
            throw new BadRequestException("No puedes suspender tu propia cuenta.");
        }

        User target = userRepo.findById(targetUserId);
        if (target == null)
            throw new ResourceNotFoundException("Usuario no encontrado.");

        if (Boolean.TRUE.equals(req.suspended)) {
            if (req.reason == null || req.reason.trim().length() < 5) {
                throw new BadRequestException(
                        "Debe proporcionar una razón válida para la suspensión (mín. 5 caracteres).");
            }

            suspensionRepo.save(targetUserId, adminId, req.reason);
        }

        if (req.suspended != null) {
            target.setSuspended(req.suspended);
        }

        userRepo.update(target);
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