package tn.fst.department_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.department_service.entities.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
