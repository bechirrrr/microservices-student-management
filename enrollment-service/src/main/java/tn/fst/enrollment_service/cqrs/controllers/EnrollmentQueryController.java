package tn.fst.enrollment_service.cqrs.controllers;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;
import tn.fst.enrollment_service.cqrs.projection.EnrollmentView;
import tn.fst.enrollment_service.cqrs.projection.EnrollmentViewList;
import tn.fst.enrollment_service.cqrs.queries.GetAllEnrollmentsQuery;
import tn.fst.enrollment_service.cqrs.queries.GetEnrollmentByIdQuery;
import tn.fst.enrollment_service.cqrs.queries.GetEnrollmentsByStudentQuery;

import java.util.List;

/**
 * API de LECTURE (Query side) : elle ne modifie rien, elle envoie des requetes.
 * Le QueryGateway transmet la requete au @QueryHandler de la projection.
 */
@RestController
@RequestMapping("/enrollments/queries")
public class EnrollmentQueryController {

    private final QueryGateway queryGateway;

    public EnrollmentQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<EnrollmentView> getAll() {
        return queryGateway.query(new GetAllEnrollmentsQuery(),
                ResponseTypes.instanceOf(EnrollmentViewList.class)).join().items();
    }

    @GetMapping("/{id}")
    public EnrollmentView getById(@PathVariable String id) {
        return queryGateway.query(new GetEnrollmentByIdQuery(id),
                ResponseTypes.instanceOf(EnrollmentView.class)).join();
    }

    @GetMapping("/student/{studentId}")
    public List<EnrollmentView> getByStudent(@PathVariable Long studentId) {
        return queryGateway.query(new GetEnrollmentsByStudentQuery(studentId),
                ResponseTypes.instanceOf(EnrollmentViewList.class)).join().items();
    }
}
