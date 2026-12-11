package tn.fst.enrollment_service.clients;

/**
 * student-service a repondu (HTTP 200) mais avec des donnees fausses ou incoherentes.
 * On la traite comme une panne : elle est comptee par le Circuit Breaker, reessayee par le Retry,
 * puis le fallback prend le relais. On ne propage jamais une donnee corrompue.
 */
public class InvalidStudentResponseException extends RuntimeException {
    public InvalidStudentResponseException(String message) {
        super(message);
    }
}
