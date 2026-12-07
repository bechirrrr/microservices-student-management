package tn.fst.enrollment_service.controllers;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;

import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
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

    // CQRS : une regle metier de l'Aggregate a refuse la commande (ex : note > 20) -> 400
    @ExceptionHandler(CommandExecutionException.class)
    public ResponseEntity<Map<String, String>> commandRejected(CommandExecutionException e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        String message = cause.getMessage() != null ? cause.getMessage() : e.getMessage();
        // La commande transite par Axon Server : Axon ajoute ce prefixe, on garde le message metier seul
        message = message.replaceFirst("^An exception was thrown by the remote message handling component: ", "");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", message));
    }

    // CQRS : aucune inscription avec cet identifiant dans l'Event Store -> 404
    @ExceptionHandler(AggregateNotFoundException.class)
    public ResponseEntity<Map<String, String>> aggregateNotFound(AggregateNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Inscription introuvable : " + e.getAggregateIdentifier()));
    }
}
