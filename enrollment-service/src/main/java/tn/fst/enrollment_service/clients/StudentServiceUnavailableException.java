package tn.fst.enrollment_service.clients;

/** Levee quand student-service ne repond pas et qu'on ne peut pas continuer sans lui. */
public class StudentServiceUnavailableException extends RuntimeException {
    public StudentServiceUnavailableException(String message) {
        super(message);
    }
}
