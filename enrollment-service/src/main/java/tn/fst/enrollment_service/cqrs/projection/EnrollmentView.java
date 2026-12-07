package tn.fst.enrollment_service.cqrs.projection;

import jakarta.persistence.*;
import lombok.*;
import tn.fst.enrollment_service.entities.Status;

import java.time.LocalDate;

/**
 * Modele de LECTURE (table enrollment_view dans MySQL).
 * Il n'est jamais modifie directement par l'API : seulement par la projection,
 * a partir des evenements.
 */
@Entity
@Table(name = "enrollment_view")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentView {

    @Id
    private String enrollmentId;
    private Long studentId;
    private String courseName;
    private LocalDate enrollmentDate;
    private Double grade;

    @Enumerated(EnumType.STRING)
    private Status status;
}
