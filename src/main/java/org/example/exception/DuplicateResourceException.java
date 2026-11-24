package org.example.exception;

/** Indica que se intenta registrar un dato que ya existe, como email o DNI. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
