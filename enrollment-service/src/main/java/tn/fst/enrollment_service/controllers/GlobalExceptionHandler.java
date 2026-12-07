package tn.fst.enrollment_service.controllers;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import tn.fst.enrollment_service.clients.StudentServiceUnavailableException;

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

    // student-service en panne pendant une creation : 503 Service Unavailable
    @ExceptionHandler(StudentServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> studentServiceDown(StudentServiceUnavailableException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", e.getMessage()));
    }

    // Rate Limiter : plus de 5 requetes par seconde -> 429 Too Many Requests
    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<Map<String, String>> tooManyRequests(RequestNotPermitted e) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of("error", "Trop de requetes : limite de 5 requetes par seconde atteinte"));
    }
}
