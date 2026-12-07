package tn.fst.enrollment_service.cqrs.queries;

/** Requete : lire les inscriptions d'un etudiant. */
public record GetEnrollmentsByStudentQuery(Long studentId) {
}
