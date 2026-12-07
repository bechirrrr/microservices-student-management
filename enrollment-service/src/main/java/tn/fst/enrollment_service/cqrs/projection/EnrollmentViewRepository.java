package tn.fst.enrollment_service.cqrs.projection;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentViewRepository extends JpaRepository<EnrollmentView, String> {

    List<EnrollmentView> findByStudentId(Long studentId);
}
