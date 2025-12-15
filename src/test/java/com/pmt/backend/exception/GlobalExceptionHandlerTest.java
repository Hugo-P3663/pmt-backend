package com.pmt.backend.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.util.Iterator;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    static final class SimplePath implements Path {
        private final String repr;
        SimplePath(String repr) { this.repr = repr; }
        @Override public Iterator<Node> iterator() { return List.<Node>of().iterator(); }
        @Override public String toString() { return repr; }
    }

    private HttpServletRequest mockReq(String uri) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn(uri);
        return req;
    }

    @Test
    @DisplayName("NotFoundException -> 404")
    void handleNotFound() {
        var res = handler.handleNotFound(new NotFoundException("X"), mockReq("/r"));
        assertThat(res.getStatusCode().value()).isEqualTo(404);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getStatus()).isEqualTo(404);
        assertThat(res.getBody().getError()).isEqualTo("Not Found");
        assertThat(res.getBody().getMessage()).isEqualTo("X");
        assertThat(res.getBody().getPath()).isEqualTo("/r");
    }

    @Test
    @DisplayName("ConflictException -> 409")
    void handleConflict() {
        var res = handler.handleConflict(new ConflictException("C"), mockReq("/r"));
        assertThat(res.getStatusCode().value()).isEqualTo(409);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getStatus()).isEqualTo(409);
        assertThat(res.getBody().getError()).isEqualTo("Conflict");
        assertThat(res.getBody().getMessage()).isEqualTo("C");
        assertThat(res.getBody().getPath()).isEqualTo("/r");
    }

    @Test
    @DisplayName("ForbiddenException -> 403")
    void handleForbidden() {
        var res = handler.handleForbidden(new ForbiddenException("F"), mockReq("/p"));
        assertThat(res.getStatusCode().value()).isEqualTo(403);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getError()).isEqualTo("Forbidden");
        assertThat(res.getBody().getMessage()).isEqualTo("F");
        assertThat(res.getBody().getPath()).isEqualTo("/p");
    }

    @Test
    @DisplayName("BadRequestException -> 400")
    void handleBadRequest() {
        var res = handler.handleBadRequest(new BadRequestException("B"), mockReq("/b"));
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getError()).isEqualTo("Bad Request");
        assertThat(res.getBody().getMessage()).isEqualTo("B");
        assertThat(res.getBody().getPath()).isEqualTo("/b");
    }

    @Test
    @DisplayName("MethodArgumentNotValidException -> 400 avec erreurs de champ")
    void handleValidation_fieldErrors() {
        BeanPropertyBindingResult br = new BeanPropertyBindingResult(new Object(), "dto");
        br.addError(new FieldError("dto", "email", "bad@example", false, null, null, "Email invalide"));
        br.addError(new FieldError("dto", "nom", null, false, null, null, "Obligatoire"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, br);

        var res = handler.handleValidation(ex, mockReq("/v"));
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getMessage()).isEqualTo("Requête invalide");
        assertThat(res.getBody().getPath()).isEqualTo("/v");
        assertThat(res.getBody().getErrors()).hasSize(2);
        assertThat(res.getBody().getErrors())
                .anySatisfy(err -> {
                    assertThat(err.getField()).isEqualTo("email");
                    assertThat(String.valueOf(err.getRejectedValue())).isEqualTo("bad@example");
                    assertThat(err.getMessage()).isEqualTo("Email invalide");
                })
                .anySatisfy(err -> {
                    assertThat(err.getField()).isEqualTo("nom");
                    assertThat(err.getRejectedValue()).isNull();
                    assertThat(err.getMessage()).isEqualTo("Obligatoire");
                });
    }

    @Test
    @DisplayName("ConstraintViolationException directe -> 400 avec violations")
    void handleConstraint_direct() {
        ConstraintViolation<?> cv1 = mock(ConstraintViolation.class);
        when(cv1.getPropertyPath()).thenReturn(new SimplePath("email"));
        when(cv1.getInvalidValue()).thenReturn("bad@example");
        when(cv1.getMessage()).thenReturn("must be a well-formed email address");

        ConstraintViolation<?> cv2 = mock(ConstraintViolation.class);
        when(cv2.getPropertyPath()).thenReturn(new SimplePath("nom"));
        when(cv2.getInvalidValue()).thenReturn(null);
        when(cv2.getMessage()).thenReturn("must not be blank");

        ConstraintViolationException ex = new ConstraintViolationException(Set.of(cv1, cv2));

        var res = handler.handleConstraint(ex, mockReq("/c"));
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getMessage()).isEqualTo("Violation de contrainte");
        assertThat(res.getBody().getErrors()).hasSize(2);
    }

    @Test
    @DisplayName("ConstraintViolationException imbriquée dans TransactionSystemException -> 400")
    void handleConstraint_wrapped_in_transaction() {
        ConstraintViolation<?> cv = mock(ConstraintViolation.class);
        when(cv.getPropertyPath()).thenReturn(new SimplePath("titre"));
        when(cv.getInvalidValue()).thenReturn("");
        when(cv.getMessage()).thenReturn("must not be blank");

        ConstraintViolationException cve = new ConstraintViolationException(Set.of(cv));
        TransactionSystemException wrapped = new TransactionSystemException("wrap", cve);

        var res = handler.handleConstraint(wrapped, mockReq("/tc"));
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getErrors()).hasSize(1);
    }

    @Test
    @DisplayName("DataIntegrityViolationException -> 409")
    void handleDataIntegrity() {
        var res = handler.handleDataIntegrity(new DataIntegrityViolationException("dup"), mockReq("/di"));
        assertThat(res.getStatusCode().value()).isEqualTo(409);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getError()).isEqualTo("Conflict");
        assertThat(res.getBody().getMessage()).isEqualTo("Contrainte d’intégrité violée");
        assertThat(res.getBody().getPath()).isEqualTo("/di");
    }

    @Test
    @DisplayName("MissingServletRequestParameterException -> 400")
    void handleMissingParam() {
        MissingServletRequestParameterException ex = new MissingServletRequestParameterException("email", "String");
        var res = handler.handleMissingParam(ex, mockReq("/mp"));
        assertThat(res.getStatusCode().value()).isEqualTo(400);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getMessage()).isEqualTo("Paramètre manquant: email");
        assertThat(res.getBody().getPath()).isEqualTo("/mp");
    }

    @Test
    @DisplayName("Exception générique -> 500 + header Connection: close")
    void handleGeneric() {
        var res = handler.handleGeneric(new RuntimeException("boom"), mockReq("/g"));
        assertThat(res.getStatusCode().value()).isEqualTo(500);
        assertThat(res.getHeaders().getFirst("Connection")).isEqualTo("close");
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().getError()).isEqualTo("Internal Server Error");
        assertThat(res.getBody().getMessage()).isEqualTo("Erreur interne");
        assertThat(res.getBody().getPath()).isEqualTo("/g");
    }
}
