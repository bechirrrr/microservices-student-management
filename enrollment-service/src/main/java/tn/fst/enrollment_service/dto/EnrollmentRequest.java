package tn.fst.enrollment_service.dto;

import tn.fst.enrollment_service.entities.Enrollment;
import tn.fst.enrollment_service.entities.Status;

import java.time.LocalDate;

/** Donnees acceptees par l'API pour une inscription (pas d'entite JPA en entree : regle Sonar S4684). */
public record EnrollmentRequest(
        Long studentId,
        String courseName,
        LocalDate enrollmentDate,
        Double grade,
        Status status) {

    public Enrollment toEntity() {
        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseName(courseName);
        enrollment.setEnrollmentDate(enrollmentDate);
        enrollment.setGrade(grade);
        enrollment.setStatus(status);
        return enrollment;
    }
}
