package com.pmt.backend.exception;

// Exception utilisée quand une ressource est en conflit avec l’état actuel
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
