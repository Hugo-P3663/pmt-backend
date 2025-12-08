package com.pmt.backend.exception;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

// Modèle d'erreur renvoyé par l'API
public class ErrorResponse {
    // Date/heure de l'erreur avec fuseau
    private OffsetDateTime timestamp;
    // Code HTTP
    private int status;
    // Libellé du statut
    private String error;
    // Message global de l'erreur
    private String message;
    // Chemin de la requête qui a provoqué l'erreur
    private String path;
    // Liste des erreurs de validation détaillées
    private List<ValidationError> errors = new ArrayList<>();

    public ErrorResponse() {}

    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = OffsetDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public List<ValidationError> getErrors() { return errors; }
    public void setErrors(List<ValidationError> errors) { this.errors = errors; }

    // Ajoute une erreur de validation pour un champ donné
    public void addValidationError(String field, Object rejectedValue, String message) {
        this.errors.add(new ValidationError(field, rejectedValue, message));
    }

    // Représente une erreur de validation pour un champ
    public static class ValidationError {
        private String field;
        private Object rejectedValue;
        private String message;

        public ValidationError() {}

        public ValidationError(String field, Object rejectedValue, String message) {
            this.field = field;
            this.rejectedValue = rejectedValue;
            this.message = message;
        }

        public String getField() { return field; }
        public void setField(String field) { this.field = field; }
        public Object getRejectedValue() { return rejectedValue; }
        public void setRejectedValue(Object rejectedValue) { this.rejectedValue = rejectedValue; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}