package tn.fst.enrollment_service.services;

import org.springframework.stereotype.Service;
import tn.fst.enrollment_service.clients.StudentClient;
import tn.fst.enrollment_service.clients.StudentDTO;
import tn.fst.enrollment_service.dto.EnrollmentDetails;
import tn.fst.enrollment_service.entities.Enrollment;
import tn.fst.enrollment_service.entities.Status;
import tn.fst.enrollment_service.repositories.EnrollmentRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentClient studentClient;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, StudentClient studentClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentClient = studentClient;
    }

    public List<Enrollment> getAll() {
        return enrollmentRepository.findAll();
    }

    public Enrollment getById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Enrollment not found: " + id));
    }

    public List<Enrollment> getByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    /**
     * Cree une inscription apres avoir verifie, par un appel synchrone a student-service,
     * que l'etudiant existe. S'il n'existe pas, Feign leve FeignException.NotFound (404).
     */
    public Enrollment create(Enrollment enrollment) {
        studentClient.getStudentById(enrollment.getStudentId());
        if (enrollment.getEnrollmentDate() == null) {
            enrollment.setEnrollmentDate(LocalDate.now());
        }
        if (enrollment.getStatus() == null) {
            enrollment.setStatus(Status.ACTIVE);
        }
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment update(Long id, Enrollment enrollment) {
        getById(id);
        enrollment.setIdEnrollment(id);
        return enrollmentRepository.save(enrollment);
    }

    public void delete(Long id) {
        enrollmentRepository.deleteById(id);
    }

    /** L'inscription + les informations de l'etudiant recuperees dans student-service. */
    public EnrollmentDetails getDetails(Long id) {
        Enrollment enrollment = getById(id);
        StudentDTO student = studentClient.getStudentById(enrollment.getStudentId());
        return new EnrollmentDetails(enrollment, student);
    }
}
