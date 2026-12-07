package tn.fst.student_service.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Un etudiant : une ligne de la table "student" dans la base student_db.
 * Pas de relation JPA vers Enrollment ou Department : ces donnees vivent dans
 * d'autres microservices (une base par service). On garde seulement departmentId.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idStudent;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String address;

    private Long departmentId;   // reference vers department-service (plus de @ManyToOne Department)
}
