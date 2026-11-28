package org.example.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Excepción cuando los datos no son válidos (Validaciones de Java)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        // Mensaje que se muestra sobre la excepción. Muestra mensaje genérico si el campo de la anotación es nulo.
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage() != null
                        ? error.getDefaultMessage()
                        : "El valor del campo no es válido")
                .findFirst()
                .orElse("La petición contiene datos no válidos");

        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                message
        );

        // HTTP 400 Bad Request
        return ResponseEntity.badRequest().body(error);
    }

    // Errores de validación defensiva detectados desde la lógica del servicio.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleInvalidArgument(IllegalArgumentException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage()
        );
        // HTTP 400 Bad Request
        return ResponseEntity.badRequest().body(error);
    }

    // JSON malformado, formato de fecha erróneo o valor de enum (Rol / EstadoIncidencia) no admitido.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "El cuerpo JSON no es válido o contiene algún valor no admitido"
        );
        // HTTP 400 Bad Request
        return ResponseEntity.badRequest().body(error);
    }

    // Parámetro de ruta o query con un tipo incompatible (ej. /incidencias/abc en vez de un número).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "El parámetro '" + ex.getName() + "' no tiene un formato válido"
        );
        // HTTP 400 Bad Request
        return ResponseEntity.badRequest().body(error);
    }

    // Excepción para cuando no se encuentran datos necesarios
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                ex.getMessage()
        );

        // HTTP 404 Not Found
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // Conflicto cuando se intenta registrar un email o DNI ya existente.
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicate(DuplicateResourceException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.CONFLICT.value(),
                "Conflict",
                ex.getMessage()
        );
        // HTTP 409 Conflict
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // Credenciales incorrectas durante el login: no se revela si falló el email o la contraseña.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.UNAUTHORIZED.value(),
                "Unauthorized",
                "Credenciales incorrectas"
        );
        // HTTP 401 Unauthorized
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    // Excepción cuando el usuario está autenticado pero no tiene permiso para el recurso
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.FORBIDDEN.value(),
                "Forbidden",
                ex.getMessage()
        );

        // HTTP 403 Forbidden
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    public record ApiError(
            Instant timestamp,
            int status,
            String error,
            String message
    ) {}

}
