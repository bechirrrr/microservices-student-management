package tn.fst.student_service.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import tn.fst.student_service.chaos.ChaosMode;
import tn.fst.student_service.chaos.ChaosState;
import tn.fst.student_service.dto.StudentDetails;
import tn.fst.student_service.dto.StudentRequest;
import tn.fst.student_service.entities.Student;
import tn.fst.student_service.services.StudentService;

import java.net.InetAddress;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final ChaosState chaosState;

    @Value("${server.port}")
    private String port;

    public StudentController(StudentService studentService, ChaosState chaosState) {
        this.studentService = studentService;
        this.chaosState = chaosState;
    }

    // Indique quelle instance a repondu : sert a verifier l'equilibrage de charge
    @GetMapping("/instance")
    public Map<String, String> instance() {
        return Map.of("service", "student-service", "port", port, "host", hostName());
    }

    @GetMapping
    public List<Student> getAll() {
        return studentService.getAll();
    }

    // Endpoint appele plus tard par enrollment-service (OpenFeign)
    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) throws InterruptedException {
        ChaosMode mode = chaosState.getMode();
        if (mode == ChaosMode.LATENCY) {
            Thread.sleep(ChaosState.LATENCY_MS);          // panne simulee : reponse trop lente
        }
        Student student = studentService.getById(id);
        if (mode == ChaosMode.CORRUPT) {
            return corrupted(student);                   // panne simulee : donnees erronees
        }
        return student;
    }

    /** Copie volontairement fausse : mauvais identifiant, nom vide, email invalide. */
    private Student corrupted(Student original) {
        Student bad = new Student();
        bad.setIdStudent(original.getIdStudent() + 1000);
        bad.setFirstName("");
        bad.setLastName(null);
        bad.setEmail("###corrompu###");
        return bad;
    }

    private String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "localhost";
        }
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
