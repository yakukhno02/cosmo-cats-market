package com.cosmocats.market.exception;

import com.cosmocats.market.featuretoggle.exception.FeatureToggleNotEnabledException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String detail = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> "Field '" + error.getField()
                        + "' " + error.getDefaultMessage())
                .collect(java.util.stream.Collectors.joining("; "));

        if (detail.isBlank()) {
            detail = "Request validation failed";
        }

        ErrorResponse error = new ErrorResponse(
                "https://cosmo-cats.market/errors/validation",
                "Validation failed",
                400,
                detail,
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFoundException(
            ProductNotFoundException exception,
            HttpServletRequest request
    ) {
        ErrorResponse error = new ErrorResponse(
                "https://cosmo-cats.market/errors/product-not-found",
                "Product not found",
                404,
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(FeatureToggleNotEnabledException.class)
    public ResponseEntity<ErrorResponse> handleFeatureToggleNotEnabledException(
            FeatureToggleNotEnabledException exception,
            HttpServletRequest request
    ) {
        ErrorResponse error = new ErrorResponse(
                "https://cosmo-cats.market/errors/feature-not-available",
                "Feature not available",
                404,
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        ErrorResponse error = new ErrorResponse(
                "https://cosmo-cats.market/errors/validation",
                "Validation failed",
                400,
                exception.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {
        ErrorResponse error = new ErrorResponse(
                "https://cosmo-cats.market/errors/conflict",
                "Conflict",
                409,
                "A product with this name already exists in this category",
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(error);
    }
}
