package com.pmt.backend.exception;

// Exception utilisée quand une ressource n’a pas été trouvée
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
