package tn.fst.student_service.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import tn.fst.student_service.dto.StudentDetails;
import tn.fst.student_service.dto.StudentRequest;
import tn.fst.student_service.entities.Student;
import tn.fst.student_service.services.StudentService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    @Value("${server.port}")
    private String port;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Indique quelle instance a repondu : sert a verifier l'equilibrage de charge
    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "student-service", "port", port);
    }

    @GetMapping
    public List<Student> getAll() {
        return studentService.getAll();
    }

    // Endpoint appele plus tard par enrollment-service (OpenFeign)
    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    // Appelle department-service : etudiant + son departement
    @GetMapping("/{id}/details")
    public StudentDetails getDetails(@PathVariable Long id) {
        return studentService.getDetails(id);
    }

    @PostMapping
    public Student create(@RequestBody StudentRequest request) {
        return studentService.save(request.toEntity());
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @RequestBody StudentRequest request) {
        Student student = request.toEntity();
        student.setIdStudent(id);
        return studentService.save(student);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }
}
