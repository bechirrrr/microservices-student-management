package tn.fst.enrollment_service.cqrs.events;

/** Evenement : l'inscription a ete annulee (statut DROPPED). */
public record EnrollmentCancelledEvent(String enrollmentId) {
}
