package tn.fst.enrollment_service.cqrs.queries;

/** Requete : lire une inscription (cote LECTURE). */
public record GetEnrollmentByIdQuery(String enrollmentId) {
}
