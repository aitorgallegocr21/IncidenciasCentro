package org.example.exception;

// Excepción personalizada para devolver 404 Not Found desde el GlobalExceptionHandler
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
