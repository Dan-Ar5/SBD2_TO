package com.library.loans.repository;

import com.library.loans.model.Suspension;

import java.time.LocalDateTime;
import java.util.Optional;

public interface ISuspensionRepository {

    /**
     * Devuelve la suspensión activa de un usuario si existe
     */
    Optional<Suspension> getActiveSuspensionByUserId(long userId);

    /**
     * Inserta una nueva suspensión
     */
    boolean insertSuspension(long userId,
                             long adminId,
                             String reason,
                             LocalDateTime startDate,
                             LocalDateTime endDate,
                             boolean isActive);
}
