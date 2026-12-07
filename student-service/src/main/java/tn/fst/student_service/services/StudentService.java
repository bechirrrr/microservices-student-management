package tn.fst.student_service.services;

import org.springframework.stereotype.Service;
import tn.fst.student_service.clients.DepartmentClient;
import tn.fst.student_service.clients.DepartmentDTO;
import tn.fst.student_service.dto.StudentDetails;
import tn.fst.student_service.entities.Student;
import tn.fst.student_service.repositories.StudentRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentClient departmentClient;

    // Injection par constructeur (bonne pratique, deja vue avec SonarQube)
    public StudentService(StudentRepository studentRepository, DepartmentClient departmentClient) {
        this.studentRepository = studentRepository;
        this.departmentClient = departmentClient;
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found: " + id));
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public void delete(Long id) {
        studentRepository.deleteById(id);
    }

    /** L'etudiant + son departement, recupere par un appel synchrone (Feign) a department-service. */
    public StudentDetails getDetails(Long id) {
        Student student = getById(id);
        DepartmentDTO department = student.getDepartmentId() == null
                ? null
                : departmentClient.getDepartmentById(student.getDepartmentId());
        return new StudentDetails(student, department);
    }
}
