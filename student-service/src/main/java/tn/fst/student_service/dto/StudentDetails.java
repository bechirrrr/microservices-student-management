package tn.fst.student_service.dto;

import tn.fst.student_service.clients.DepartmentDTO;
import tn.fst.student_service.entities.Student;

/** Reponse composee : l'etudiant (student_db) + son departement (lu dans department-service). */
public record StudentDetails(Student student, DepartmentDTO department) {
}
