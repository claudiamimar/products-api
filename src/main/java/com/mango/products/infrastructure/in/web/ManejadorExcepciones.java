package com.mango.products.infrastructure.in.web;

import com.mango.products.domain.exception.*;
import com.mango.products.infrastructure.in.web.dto.RespuestaError;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class ManejadorExcepciones {

    @ExceptionHandler({ExcepcionProductoNoEncontrado.class, ExcepcionPrecioNoEncontrado.class, ExcepcionPrecioVigenteNoEncontrado.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RespuestaError handleNotFound(RuntimeException ex) {
        return new RespuestaError(
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage(),
                null,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(ExcepcionFechaPrecioInvalida.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public RespuestaError handleUnprocessableEntity(RuntimeException ex) {
        return new RespuestaError(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Unprocessable Entity",
                ex.getMessage(),
                null,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError handleValidationException(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getAllErrors().stream()
                .map(error -> {
                    if (error instanceof FieldError fieldError) {
                        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .toList();

        return new RespuestaError(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "Validation failed",
                details,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespuestaError handleBadRequest(Exception ex) {
        return new RespuestaError(
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage(),
                null,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler({ExcepcionPrecioSolapado.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public RespuestaError handleConflict(RuntimeException ex) {
        return new RespuestaError(
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage(),
                null,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public RespuestaError handleGenericException(Exception ex) {
        return new RespuestaError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                "An unexpected error occurred",
                null,
                LocalDateTime.now()
        );
    }
}
