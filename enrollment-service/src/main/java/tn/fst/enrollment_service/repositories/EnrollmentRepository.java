package tn.fst.enrollment_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.enrollment_service.entities.Enrollment;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Requete derivee du nom de la methode : SELECT * FROM enrollment WHERE student_id = ?
    List<Enrollment> findByStudentId(Long studentId);
}
