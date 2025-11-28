package com.library.common.http;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.library.common.exception.BadRequestException;
import com.library.common.exception.DataAccessException;
import com.library.common.exception.ForbiddenException;
import com.library.common.exception.ResourceNotFoundException;
import com.library.common.exception.UnauthorizedException;
import com.library.common.exception.ValidationException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class GlobalExceptionHandler implements HttpHandler {
    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionHandler.class.getName());
    private final HttpHandler delegate;

    public GlobalExceptionHandler(HttpHandler delegate) {
        this.delegate = delegate;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            delegate.handle(ex);
        } catch (Exception e) {
            handleException(ex, e);
        }
    }

    private void handleException(HttpExchange ex, Exception e) throws IOException {
        if (ex.getResponseCode() != -1) {
            LOGGER.warning("La respuesta ya fue enviada, no se puede manejar la excepción: " + e.getMessage());
            return;
        }

        int status = 500;
        String message = "Error interno del servidor";

        if (e instanceof ValidationException || e instanceof IllegalArgumentException
                || e instanceof BadRequestException) {
            status = 400;
            message = e.getMessage();
        } else if (e instanceof UnauthorizedException) {
            status = 401;
            message = e.getMessage();
        } else if (e instanceof ForbiddenException) {
            status = 403;
            message = e.getMessage();
        } else if (e instanceof ResourceNotFoundException) {
            status = 404;
            message = e.getMessage();
        } else if (e instanceof DataAccessException) {
            LOGGER.log(Level.SEVERE, "Fallo de Base de Datos", e);
            status = 503;
            message = "Error temporal del sistema. Intente más tarde.";
        } else if (e instanceof RuntimeException && e.getCause() != null) {
            LOGGER.log(Level.SEVERE, "Error no controlado (Runtime)", e);
        } else {
            LOGGER.log(Level.SEVERE, "Error crítico del servidor", e);
        }

        JsonUtil.sendError(ex, message, status);
    }
}