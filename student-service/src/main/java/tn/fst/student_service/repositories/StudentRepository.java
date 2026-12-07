package tn.fst.student_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.student_service.entities.Student;

/** save, findById, findAll, deleteById sont fournis par JpaRepository. */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
