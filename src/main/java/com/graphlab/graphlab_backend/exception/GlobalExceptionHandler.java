package com.graphlab.graphlab_backend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/**
 * Transforme toutes les erreurs en réponses JSON homogènes :
 * { timestamp, status, error, message, details }.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Règle métier violée par le graphe envoyé. */
    @ExceptionHandler(InvalidGraphException.class)
    public ResponseEntity<ApiError> handleInvalidGraph(InvalidGraphException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
    }

    /** Sommet demandé introuvable dans le graphe. */
    @ExceptionHandler(NodeNotFoundException.class)
    public ResponseEntity<ApiError> handleNodeNotFound(NodeNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    /** Contraintes Bean Validation (@NotBlank, @Size...) non respectées. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " : " + e.getDefaultMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Données invalides.", details);
    }

    /** JSON mal formé ou champ de mauvais type. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Corps de requête JSON illisible ou incomplet.", List.of());
    }

    /** Identifiant d'URL invalide (ex. /api/graphs/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, "Paramètre '" + ex.getName() + "' invalide.", List.of());
    }

    /**
     * Filet de sécurité. Les erreurs HTTP de Spring (404, 405, 415, ResponseStatusException...)
     * implémentent {@link org.springframework.web.ErrorResponse} : on garde leur code.
     * Tout le reste est une erreur interne : détail dans les logs, message neutre au client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex) {
        if (ex instanceof org.springframework.web.ErrorResponse springError) {
            String detail = springError.getBody().getDetail();
            return build(springError.getStatusCode(), detail, List.of());
        }
        log.error("Erreur interne non prévue", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur.", List.of());
    }

    private ResponseEntity<ApiError> build(HttpStatusCode code, String message, List<String> details) {
        HttpStatus resolved = HttpStatus.resolve(code.value());
        String reason = resolved != null ? resolved.getReasonPhrase() : "Erreur";
        String text = (message == null || message.isBlank()) ? reason : message;
        return ResponseEntity.status(code).body(ApiError.of(code.value(), reason, text, details));
    }
}