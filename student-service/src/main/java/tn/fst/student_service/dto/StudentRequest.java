package tn.fst.student_service.dto;

import tn.fst.student_service.entities.Student;

import java.time.LocalDate;

/**
 * Donnees acceptees par l'API (et seulement celles-ci) pour creer ou modifier un etudiant.
 * On ne recoit jamais directement l'entite JPA : un client ne peut pas imposer idStudent
 * ni d'autres champs non prevus (faille "mass assignment", regle Sonar S4684).
 */
public record StudentRequest(
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        String address,
        Long departmentId) {

    public Student toEntity() {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPhone(phone);
        student.setDateOfBirth(dateOfBirth);
        student.setAddress(address);
        student.setDepartmentId(departmentId);
        return student;
    }
}
