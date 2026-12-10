package tn.fst.enrollment_service.controllers;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.web.bind.annotation.*;
import tn.fst.enrollment_service.dto.EnrollmentDetails;
import tn.fst.enrollment_service.dto.EnrollmentRequest;
import tn.fst.enrollment_service.entities.Enrollment;
import tn.fst.enrollment_service.services.EnrollmentService;

import java.util.List;

@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public List<Enrollment> getAll() {
        return enrollmentService.getAll();
    }

    @GetMapping("/{id}")
    public Enrollment getById(@PathVariable Long id) {
        return enrollmentService.getById(id);
    }

    // Appelle student-service : inscription + infos de l'etudiant.
    // Rate Limiter : au plus 5 requetes par seconde (au-dela : 429, voir GlobalExceptionHandler)
    @RateLimiter(name = "enrollmentApi")
    @GetMapping("/{id}/details")
    public EnrollmentDetails getDetails(@PathVariable Long id) {
        return enrollmentService.getDetails(id);
    }

    @GetMapping("/student/{studentId}")
    public List<Enrollment> getByStudent(@PathVariable Long studentId) {
        return enrollmentService.getByStudent(studentId);
    }

    @PostMapping
    public Enrollment create(@RequestBody EnrollmentRequest request) {
        return enrollmentService.create(request.toEntity());
    }

    @PutMapping("/{id}")
    public Enrollment update(@PathVariable Long id, @RequestBody EnrollmentRequest request) {
        return enrollmentService.update(id, request.toEntity());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        enrollmentService.delete(id);
    }
}
