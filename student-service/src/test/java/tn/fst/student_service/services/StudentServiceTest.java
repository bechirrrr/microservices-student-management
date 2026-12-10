package tn.fst.student_service.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.fst.student_service.clients.DepartmentClient;
import tn.fst.student_service.clients.DepartmentDTO;
import tn.fst.student_service.dto.StudentDetails;
import tn.fst.student_service.entities.Student;
import tn.fst.student_service.repositories.StudentRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests unitaires (Mockito) : le repository ET le client Feign sont simules. */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private DepartmentClient departmentClient;
    @InjectMocks
    private StudentService studentService;

    private Student student(Long id, Long departmentId) {
        Student s = new Student();
        s.setIdStudent(id);
        s.setFirstName("Bechir");
        s.setDepartmentId(departmentId);
        return s;
    }

    @Test
    void getAllReturnsRepositoryContent() {
        when(studentRepository.findAll()).thenReturn(List.of(student(1L, null)));
        assertEquals(1, studentService.getAll().size());
    }

    @Test
    void getByIdThrowsWhenStudentIsMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> studentService.getById(99L));
    }

    @Test
    void getDetailsCallsDepartmentServiceThroughFeign() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student(1L, 5L)));
        when(departmentClient.getDepartmentById(5L))
                .thenReturn(new DepartmentDTO(5L, "Informatique", "Bloc A", "71000000", "Dr. Ben Ali"));

        StudentDetails details = studentService.getDetails(1L);

        assertEquals("Informatique", details.department().name());
        verify(departmentClient).getDepartmentById(5L);
    }

    @Test
    void getDetailsWithoutDepartmentDoesNotCallFeign() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student(1L, null)));

        StudentDetails details = studentService.getDetails(1L);

        assertNull(details.department());
        verifyNoInteractions(departmentClient);
    }

    @Test
    void saveDelegatesToRepository() {
        Student s = student(null, null);
        when(studentRepository.save(s)).thenReturn(student(1L, null));
        assertEquals(1L, studentService.save(s).getIdStudent());
    }
}
