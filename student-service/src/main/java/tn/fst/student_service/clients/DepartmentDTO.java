package tn.fst.student_service.clients;

/** Donnees d'un departement renvoyees par department-service (pas une entite). */
public record DepartmentDTO(Long idDepartment, String name, String location, String phone, String head) {
}
