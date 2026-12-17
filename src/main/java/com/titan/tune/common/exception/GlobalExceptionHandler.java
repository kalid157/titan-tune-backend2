package com.titan.tune.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ══════════════════════════════════════════════════════════
    // 400 — Validation @Valid (ex: @NotBlank, @NotNull)
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> fields.put(e.getField(), e.getDefaultMessage()));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 400);
        body.put("message", "Validation échouée");
        body.put("details", fields);
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.badRequest().body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 400 — JSON invalide ou corps manquant
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleBadJson(HttpMessageNotReadableException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 400);
        body.put("message", "Corps JSON invalide ou manquant");
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.badRequest().body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 400 — Paramètre ou partie multipart manquant
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MissingServletRequestPartException.class
    })
    public ResponseEntity<Map<String, Object>> handleMissingParam(Exception ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 400);
        body.put("message", "Paramètre requis manquant : " + ex.getMessage());
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.badRequest().body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 400 — Type de paramètre invalide (ex: String au lieu de Boolean)
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 400);
        body.put("message", "Type de paramètre invalide pour : " + ex.getName());
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.badRequest().body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 409 — Erreur métier (ex: limite de 2 karaokés atteinte)
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 409);
        body.put("message", ex.getMessage() != null ? ex.getMessage() : "Requête invalide");
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 404 — Ressource introuvable
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 404);
        body.put("message", ex.getMessage() != null ? ex.getMessage() : "Ressource introuvable");
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 413 — Fichier trop volumineux (karaoké > 25 Mo)
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUpload(MaxUploadSizeExceededException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 413);
        body.put("message", "Fichier trop volumineux (max 25 Mo)");
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 401 / 403 / autres — ResponseStatusException explicite
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", ex.getStatusCode().value());
        body.put("message", ex.getReason() != null ? ex.getReason() : "Erreur");
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(ex.getStatusCode()).body(body);
    }

    // ══════════════════════════════════════════════════════════
    // 500 — Fallback : erreur inattendue
    // ══════════════════════════════════════════════════════════
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        ex.printStackTrace();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 500);
        body.put("message", "Une erreur inattendue est survenue");
        body.put("details", ex.getMessage() != null ? ex.getMessage() : "");
        body.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}