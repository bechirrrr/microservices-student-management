package tn.fst.enrollment_service.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Une inscription : une ligne de la table "enrollment" dans la base enrollment_db.
 * L'etudiant n'est plus une relation JPA (@ManyToOne Student) comme dans le monolithe :
 * il vit dans student-service, avec sa propre base. On garde seulement son identifiant.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEnrollment;

    private Long studentId;          // reference vers student-service
    private String courseName;
    private LocalDate enrollmentDate;
    private Double grade;

    @Enumerated(EnumType.STRING)
    private Status status;
}
