package com.codersHub.AniTracker.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import tools.jackson.databind.exc.InvalidFormatException;


import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {



    // Validation errors: Missing names or missing enum fields.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception){
        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(error.getField(), error.getDefaultMessage())
                );

        ErrorResponse response = new ErrorResponse(
                400,
                "Validation failed",
                errors
        );

        return ResponseEntity.badRequest().body(response);
    }



    // Resource not found: Requests for media IDs that don't exist return 404 Not Found.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            ResourceNotFoundException exception) {

        ErrorResponse response = new ErrorResponse(
                404,
                exception.getMessage(),
                null
        );

        return ResponseEntity.status(404).body(response);
    }

    // Duplicate resource: Conflicting unique values (e.g., email, username, or duplicate library entry) return 409 Conflict.
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(
            DuplicateResourceException exception) {

        ErrorResponse response = new ErrorResponse(
                409,
                exception.getMessage(),
                null
        );

        return ResponseEntity.status(409).body(response);
    }

    // Unauthorized: Invalid credentials or missing/invalid authentication return 401 Unauthorized.
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(
            UnauthorizedException exception) {

        ErrorResponse response = new ErrorResponse(
                401,
                exception.getMessage(),
                null
        );

        return ResponseEntity.status(401).body(response);
    }

    // Bad request arguments: Domain rule violations (e.g., episodesWatched exceeding totalEpisodes) return 400 Bad Request.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException exception) {

        ErrorResponse response = new ErrorResponse(
                400,
                exception.getMessage(),
                null
        );

        return ResponseEntity.badRequest().body(response);
    }




    // Invalid request values: Invalid enum values such as ANIMEE or WATCHING return 400 Bad Request with the offending field and value.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequestBody(
            HttpMessageNotReadableException exception) {

        Map<String, String> errors = new HashMap<>();

        Throwable cause = exception.getCause();

        while (cause != null && !(cause instanceof InvalidFormatException)) {
            cause = cause.getCause();
        }

        if (cause instanceof InvalidFormatException invalidFormatException) {

            String fieldName = invalidFormatException.getPath()
                    .get(invalidFormatException.getPath().size() - 1)
                    .getPropertyName();


            Object invalidValue = invalidFormatException.getValue();

            Class<?> targetType = invalidFormatException.getTargetType();

            String message;

            if (targetType.isEnum()) {
                String allowedValues = java.util.Arrays.stream(
                                targetType.getEnumConstants()
                        )
                        .map(Object::toString)
                        .collect(java.util.stream.Collectors.joining(", "));

                message = "Invalid value '" + invalidValue
                        + "'. Allowed values: " + allowedValues;
            } else {
                message = "Invalid value '" + invalidValue + "'.";
            }

            errors.put(fieldName, message);


        } else {
            errors.put(
                    "body",
                    "Invalid request body. Check the values and JSON format."
            );
        }

        ErrorResponse response = new ErrorResponse(
                400,
                "Invalid request value",
                errors
        );

        return ResponseEntity.badRequest().body(response);
    }


}
