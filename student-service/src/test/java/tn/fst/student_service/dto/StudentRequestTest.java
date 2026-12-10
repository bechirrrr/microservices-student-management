package tn.fst.student_service.dto;

import org.junit.jupiter.api.Test;
import tn.fst.student_service.entities.Student;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class StudentRequestTest {

    @Test
    void toEntityCopiesAllowedFieldsOnly() {
        StudentRequest request = new StudentRequest("Bechir", "Marweni", "bechir@test.tn",
                "22000000", LocalDate.of(2003, 5, 10), "Tunis", 1L);

        Student student = request.toEntity();

        assertNull(student.getIdStudent());           // l'id ne vient jamais du client
        assertEquals("Bechir", student.getFirstName());
        assertEquals("Marweni", student.getLastName());
        assertEquals("bechir@test.tn", student.getEmail());
        assertEquals("22000000", student.getPhone());
        assertEquals(LocalDate.of(2003, 5, 10), student.getDateOfBirth());
        assertEquals("Tunis", student.getAddress());
        assertEquals(1L, student.getDepartmentId());
    }
}
