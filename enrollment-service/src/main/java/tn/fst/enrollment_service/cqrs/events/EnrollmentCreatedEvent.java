package tn.fst.enrollment_service.cqrs.events;

import java.time.LocalDate;

/** Evenement : FAIT ACCOMPLI (verbe au passe). Stocke dans l'Event Store d'Axon Server. */
public record EnrollmentCreatedEvent(
        String enrollmentId,
        Long studentId,
        String courseName,
        LocalDate enrollmentDate) {
}
