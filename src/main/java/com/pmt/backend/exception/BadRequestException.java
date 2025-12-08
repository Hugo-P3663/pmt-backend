package com.pmt.backend.exception;

// Exception métier pour signaler une requête invalide
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}
