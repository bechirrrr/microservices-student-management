package tn.fst.enrollment_service.cqrs.controllers;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;
import tn.fst.enrollment_service.clients.ResilientStudentClient;
import tn.fst.enrollment_service.clients.StudentDTO;
import tn.fst.enrollment_service.clients.StudentServiceUnavailableException;
import tn.fst.enrollment_service.cqrs.commands.AssignGradeCommand;
import tn.fst.enrollment_service.cqrs.commands.CancelEnrollmentCommand;
import tn.fst.enrollment_service.cqrs.commands.CreateEnrollmentCommand;

import java.util.Map;
import java.util.UUID;

/**
 * API d'ECRITURE (Command side) : elle ne lit rien, elle envoie des commandes.
 * Le CommandGateway transmet la commande a Axon Server, qui la route vers l'Aggregate.
 */
@RestController
@RequestMapping("/enrollments/commands")
public class EnrollmentCommandController {

    private final CommandGateway commandGateway;
    private final ResilientStudentClient studentClient;

    public EnrollmentCommandController(CommandGateway commandGateway, ResilientStudentClient studentClient) {
        this.commandGateway = commandGateway;
        this.studentClient = studentClient;
    }

    public record CreateRequest(Long studentId, String courseName) { }

    public record GradeRequest(Double grade) { }

    @PostMapping
    public Map<String, String> create(@RequestBody CreateRequest request) {
        // Verification synchrone de l'etudiant (Feign + Resilience4j), comme dans le CRUD
        StudentDTO student = studentClient.getStudent(request.studentId());
        if (ResilientStudentClient.isFallback(student)) {
            throw new StudentServiceUnavailableException("student-service indisponible : inscription impossible");
        }
        String id = UUID.randomUUID().toString();
        commandGateway.sendAndWait(new CreateEnrollmentCommand(id, request.studentId(), request.courseName()));
        return Map.of("enrollmentId", id);
    }

    @PutMapping("/{id}/grade")
    public Map<String, String> assignGrade(@PathVariable String id, @RequestBody GradeRequest request) {
        commandGateway.sendAndWait(new AssignGradeCommand(id, request.grade()));
        return Map.of("enrollmentId", id, "result", "grade assigned");
    }

    @DeleteMapping("/{id}")
    public Map<String, String> cancel(@PathVariable String id) {
        commandGateway.sendAndWait(new CancelEnrollmentCommand(id));
        return Map.of("enrollmentId", id, "result", "cancelled");
    }
}
