package tn.fst.department_service.dto;

import tn.fst.department_service.entities.Department;

/** Donnees acceptees par l'API pour un departement (pas d'entite JPA en entree : regle Sonar S4684). */
public record DepartmentRequest(String name, String location, String phone, String head) {

    public Department toEntity() {
        Department department = new Department();
        department.setName(name);
        department.setLocation(location);
        department.setPhone(phone);
        department.setHead(head);
        return department;
    }
}
