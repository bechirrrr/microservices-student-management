package tn.fst.enrollment_service.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.fst.enrollment_service.clients.ResilientStudentClient;
import tn.fst.enrollment_service.clients.StudentDTO;
import tn.fst.enrollment_service.clients.StudentServiceUnavailableException;
import tn.fst.enrollment_service.dto.EnrollmentDetails;
import tn.fst.enrollment_service.entities.Enrollment;
import tn.fst.enrollment_service.entities.Status;
import tn.fst.enrollment_service.repositories.EnrollmentRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du service CRUD : le repository ET le client vers student-service sont simules.
 * On verifie en particulier le comportement quand student-service est en panne (fallback).
 */
@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private ResilientStudentClient studentClient;
    @InjectMocks
    private EnrollmentService enrollmentService;

    private final StudentDTO bechir = new StudentDTO(1L, "Bechir", "Marweni", "bechir@test.tn", null, null, "Tunis");
    private final StudentDTO fallback = new StudentDTO(1L, "Indisponible", "Indisponible", null, null, null, "...");

    private Enrollment enrollment(Long id) {
        Enrollment e = new Enrollment();
        e.setIdEnrollment(id);
        e.setStudentId(1L);
        e.setCourseName("Microservices");
        return e;
    }

    @Test
    void createSetsTodayAndActiveStatusWhenStudentExists() {
        when(studentClient.getStudent(1L)).thenReturn(bechir);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        Enrollment created = enrollmentService.create(enrollment(null));

        assertEquals(LocalDate.now(), created.getEnrollmentDate());
        assertEquals(Status.ACTIVE, created.getStatus());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void createIsRefusedWhenStudentServiceIsDown() {
        when(studentClient.getStudent(1L)).thenReturn(fallback);   // reponse du fallback

        assertThrows(StudentServiceUnavailableException.class, () -> enrollmentService.create(enrollment(null)));
        verify(enrollmentRepository, never()).save(any());          // rien n'est enregistre
    }

    @Test
    void getDetailsCombinesEnrollmentAndStudent() {
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment(1L)));
        when(studentClient.getStudent(1L)).thenReturn(bechir);

        EnrollmentDetails details = enrollmentService.getDetails(1L);

        assertEquals("Microservices", details.enrollment().getCourseName());
        assertEquals("Bechir", details.student().firstName());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(enrollmentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> enrollmentService.getById(99L));
    }

    @Test
    void updateKeepsTheIdFromTheUrl() {
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment(1L)));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        Enrollment updated = enrollmentService.update(1L, enrollment(null));

        assertEquals(1L, updated.getIdEnrollment());
    }

    @Test
    void getAllAndGetByStudentAndDeleteUseTheRepository() {
        when(enrollmentRepository.findAll()).thenReturn(List.of(enrollment(1L)));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment(1L)));

        assertEquals(1, enrollmentService.getAll().size());
        assertEquals(1, enrollmentService.getByStudent(1L).size());
        enrollmentService.delete(1L);
        verify(enrollmentRepository).deleteById(1L);
    }
}
