package tn.fst.enrollment_service.controllers;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;

/** Transforme les erreurs en reponses HTTP claires au lieu d'une erreur 500. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // student-service a repondu 404 : l'etudiant n'existe pas
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, String>> studentNotFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Student not found in student-service"));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
    }
}
