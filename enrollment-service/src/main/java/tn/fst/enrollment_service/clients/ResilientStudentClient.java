package tn.fst.enrollment_service.clients;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Enveloppe "resiliente" autour du client Feign vers student-service.
 *
 * Ordre d'execution des annotations (Resilience4j) :
 *   Retry( CircuitBreaker( appel Feign ) )
 *   1. Le Circuit Breaker compte les echecs ; s'il y en a trop, il "s'ouvre"
 *      et bloque les appels pendant 10 s (on ne harcele pas un service en panne).
 *   2. Le Retry reessaie jusqu'a 3 fois, avec 500 ms d'attente entre deux essais.
 *   3. Si tout echoue, la methode fallback est appelee a la place.
 * Les reglages (3 essais, 500 ms, seuil d'echec...) sont dans enrollment-service.yml (Config Server).
 */
@Component
public class ResilientStudentClient {

    private static final Logger log = LoggerFactory.getLogger(ResilientStudentClient.class);
    private static final String STUDENT_SERVICE = "studentService";

    private final StudentClient studentClient;

    public ResilientStudentClient(StudentClient studentClient) {
        this.studentClient = studentClient;
    }

    @Retry(name = STUDENT_SERVICE, fallbackMethod = "studentFallback")
    @CircuitBreaker(name = STUDENT_SERVICE)
    public StudentDTO getStudent(Long id) {
        log.info("Appel de student-service pour l'etudiant {}", id);
        return studentClient.getStudentById(id);
    }

    /**
     * Fallback : reponse de secours quand student-service est en panne, trop lent
     * (> 5 s) ou injoignable, ou quand le circuit est ouvert.
     * Meme signature que getStudent + l'exception en dernier parametre.
     */
    // Visibilite "package" (et non private) : permet de tester le fallback directement
    StudentDTO studentFallback(Long id, Throwable t) {
        // Un 404 n'est pas une panne : l'etudiant n'existe pas. On ne masque pas cette erreur.
        if (t instanceof FeignException.NotFound notFound) {
            throw notFound;
        }
        log.warn("Fallback pour l'etudiant {} : student-service indisponible ({})", id, t.getClass().getSimpleName());
        return new StudentDTO(id, "Indisponible", "Indisponible", null, null, null,
                "student-service ne repond pas, donnees temporairement indisponibles");
    }

    /** Vrai si l'objet vient du fallback (et non de student-service). */
    public static boolean isFallback(StudentDTO student) {
        return student != null && "Indisponible".equals(student.firstName());
    }
}
