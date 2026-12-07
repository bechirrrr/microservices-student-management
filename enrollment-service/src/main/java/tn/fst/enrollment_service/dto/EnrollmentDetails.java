package tn.fst.enrollment_service.dto;

import tn.fst.enrollment_service.clients.StudentDTO;
import tn.fst.enrollment_service.entities.Enrollment;

/** Reponse composee : l'inscription (enrollment_db) + l'etudiant (lu dans student-service). */
public record EnrollmentDetails(Enrollment enrollment, StudentDTO student) {
}
