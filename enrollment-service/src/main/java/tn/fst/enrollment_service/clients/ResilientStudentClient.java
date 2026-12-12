package tn.fst.enrollment_service.clients;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Objects;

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
        StudentDTO student = studentClient.getStudentById(id);
        validate(id, student);        // defaillance "reponse incorrecte"
        return student;
    }

    /** Verifie que la reponse est coherente avant de l'utiliser. */
    void validate(Long expectedId, StudentDTO student) {
        if (student == null) {
            throw new InvalidStudentResponseException("Reponse vide");
        }
        if (!Objects.equals(expectedId, student.idStudent())) {
            throw new InvalidStudentResponseException(
                    "Identifiant incoherent : attendu " + expectedId + ", recu " + student.idStudent());
        }
        if (isBlank(student.firstName()) || isBlank(student.lastName())) {
            throw new InvalidStudentResponseException("Nom ou prenom manquant");
        }
        if (student.email() != null && !student.email().isBlank() && !student.email().contains("@")) {
            throw new InvalidStudentResponseException("Email invalide : " + student.email());
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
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
        String reason = reason(t);
        log.warn("Fallback pour l'etudiant {} : {} ({})", id, reason, t.getClass().getSimpleName());
        // Le champ address transporte la raison, affichee par le frontend
        return new StudentDTO(id, "Indisponible", "Indisponible", null, null, null, reason);
    }

    /** Traduit l'exception en type de defaillance (celles de l'enonce). */
    static String reason(Throwable t) {
        if (t instanceof io.github.resilience4j.circuitbreaker.CallNotPermittedException) {
            return "Circuit ouvert : student-service est mis a l'ecart pendant 30 s";
        }
        if (t instanceof InvalidStudentResponseException) {
            return "Reponse incorrecte de student-service : " + t.getMessage();
        }
        if (hasCause(t, SocketTimeoutException.class)) {
            return "Temps de reponse depasse (> 5 s)";
        }
        if (hasCause(t, UnknownHostException.class) || hasCause(t, ConnectException.class)) {
            return "Erreur reseau : student-service injoignable";
        }
        if (t instanceof FeignException.ServiceUnavailable) {
            return "Erreur reseau : aucune instance de student-service trouvee dans Eureka (service arrete ou nom mal configure)";
        }
        if (t instanceof FeignException fe && fe.status() >= 500) {
            return "Erreur interne de student-service (" + fe.status() + ") : une de ses dependances (base de donnees ?) est inaccessible";
        }
        return "student-service indisponible : " + t.getClass().getSimpleName();
    }

    private static boolean hasCause(Throwable t, Class<? extends Throwable> type) {
        for (Throwable c = t; c != null; c = c.getCause()) {
            if (type.isInstance(c)) {
                return true;
            }
            if (c.getCause() == c) {
                break;
            }
        }
        return false;
    }

    /** Vrai si l'objet vient du fallback (et non de student-service). */
    public static boolean isFallback(StudentDTO student) {
        return student != null && "Indisponible".equals(student.firstName());
    }
}
