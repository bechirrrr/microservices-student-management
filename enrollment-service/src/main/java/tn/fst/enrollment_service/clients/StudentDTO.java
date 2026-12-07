package tn.fst.enrollment_service.clients;

import java.time.LocalDate;

/**
 * Copie des champs de Student renvoyes par student-service.
 * Ce n'est pas une entite : on ne stocke pas l'etudiant ici, on le lit a la demande.
 */
public record StudentDTO(
        Long idStudent,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate dateOfBirth,
        String address) {
}
