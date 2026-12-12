package tn.fst.enrollment_service.cqrs.projection;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCancelledEvent;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCreatedEvent;
import tn.fst.enrollment_service.cqrs.events.GradeAssignedEvent;
import tn.fst.enrollment_service.cqrs.queries.GetAllEnrollmentsQuery;
import tn.fst.enrollment_service.cqrs.queries.GetEnrollmentByIdQuery;
import tn.fst.enrollment_service.cqrs.queries.GetEnrollmentsByStudentQuery;
import tn.fst.enrollment_service.entities.Status;

/**
 * Le Projecteur : coeur du cote LECTURE.
 *  - @EventHandler : ecoute les evenements et met a jour la table enrollment_view (MySQL).
 *  - @QueryHandler : repond aux requetes en lisant cette table.
 */
@Component
public class EnrollmentProjection {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentProjection.class);

    private final EnrollmentViewRepository repository;

    public EnrollmentProjection(EnrollmentViewRepository repository) {
        this.repository = repository;
    }

    // ----- Evenements -> mise a jour du modele de lecture -----

    @EventHandler
    public void on(EnrollmentCreatedEvent event) {
        log.info("Projection : inscription {} creee", event.enrollmentId());
        repository.save(new EnrollmentView(event.enrollmentId(), event.studentId(), event.courseName(),
                event.enrollmentDate(), null, Status.ACTIVE));
    }

    @EventHandler
    public void on(GradeAssignedEvent event) {
        log.info("Projection : note {} pour l'inscription {}", event.grade(), event.enrollmentId());
        repository.findById(event.enrollmentId()).ifPresent(view -> {
            view.setGrade(event.grade());
            view.setStatus(event.grade() >= 10 ? Status.COMPLETED : Status.FAILED);
            repository.save(view);
        });
    }

    @EventHandler
    public void on(EnrollmentCancelledEvent event) {
        log.info("Projection : inscription {} annulee", event.enrollmentId());
        repository.findById(event.enrollmentId()).ifPresent(view -> {
            view.setStatus(Status.DROPPED);
            repository.save(view);
        });
    }

    // ----- Requetes -> lecture -----

    @QueryHandler
    public EnrollmentView handle(GetEnrollmentByIdQuery query) {
        return repository.findById(query.enrollmentId()).orElse(null);
    }

    @QueryHandler
    public EnrollmentViewList handle(GetAllEnrollmentsQuery query) {
        return new EnrollmentViewList(repository.findAll());
    }

    @QueryHandler
    public EnrollmentViewList handle(GetEnrollmentsByStudentQuery query) {
        return new EnrollmentViewList(repository.findByStudentId(query.studentId()));
    }
}
