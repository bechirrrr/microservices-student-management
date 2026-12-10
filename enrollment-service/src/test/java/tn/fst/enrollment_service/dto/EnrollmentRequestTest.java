package tn.fst.enrollment_service.dto;

import org.junit.jupiter.api.Test;
import tn.fst.enrollment_service.entities.Enrollment;
import tn.fst.enrollment_service.entities.Status;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentRequestTest {

    @Test
    void toEntityCopiesAllowedFieldsOnly() {
        Enrollment enrollment = new EnrollmentRequest(1L, "DevOps", LocalDate.of(2026, 12, 1), 15.0, Status.ACTIVE)
                .toEntity();

        assertNull(enrollment.getIdEnrollment());
        assertEquals(1L, enrollment.getStudentId());
        assertEquals("DevOps", enrollment.getCourseName());
        assertEquals(LocalDate.of(2026, 12, 1), enrollment.getEnrollmentDate());
        assertEquals(15.0, enrollment.getGrade());
        assertEquals(Status.ACTIVE, enrollment.getStatus());
    }
}
