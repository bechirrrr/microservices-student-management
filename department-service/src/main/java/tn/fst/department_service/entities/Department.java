package tn.fst.department_service.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Un departement : une ligne de la table "department" dans la base department_db.
 * Plus de liste d'etudiants (@OneToMany) comme dans le monolithe : les etudiants
 * sont dans student-service, qui garde seulement un departmentId.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDepartment;
    private String name;
    private String location;
    private String phone;
    private String head;   // chef de departement
}
