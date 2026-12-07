package tn.fst.enrollment_service.cqrs.events;

/** Evenement : une note a ete attribuee (l'inscription passe a COMPLETED ou FAILED). */
public record GradeAssignedEvent(String enrollmentId, Double grade) {
}
