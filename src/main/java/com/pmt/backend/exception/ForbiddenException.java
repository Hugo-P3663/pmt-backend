package com.pmt.backend.exception;

// Exception utilisée quand l’utilisateur n’a pas le droit d’accéder à une ressource
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}
