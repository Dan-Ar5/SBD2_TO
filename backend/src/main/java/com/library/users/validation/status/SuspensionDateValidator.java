package com.library.users.validation.status;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import com.library.common.exception.BadRequestException;
import com.library.common.validation.Validator;
import com.library.users.dto.ChangeStatusRequest;

public class SuspensionDateValidator implements Validator<ChangeStatusRequest> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void validate(ChangeStatusRequest req) {
        if (req.endDate != null && !req.endDate.isBlank()) {
            try {
                LocalDateTime end = LocalDateTime.parse(req.endDate, FORMATTER);
                if (end.isBefore(LocalDateTime.now())) {
                    throw new BadRequestException("La fecha de fin no puede ser anterior a la actual.");
                }
            } catch (DateTimeParseException e) {
                throw new BadRequestException("Formato de fecha inválido. Use 'yyyy-MM-dd HH:mm'");
            }
        }
    }
}