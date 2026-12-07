package tn.fst.enrollment_service.cqrs.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;
import tn.fst.enrollment_service.cqrs.commands.AssignGradeCommand;
import tn.fst.enrollment_service.cqrs.commands.CancelEnrollmentCommand;
import tn.fst.enrollment_service.cqrs.commands.CreateEnrollmentCommand;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCancelledEvent;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCreatedEvent;
import tn.fst.enrollment_service.cqrs.events.GradeAssignedEvent;
import tn.fst.enrollment_service.entities.Status;

import java.time.LocalDate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/**
 * L'Aggregate : coeur du cote ECRITURE.
 *  - @CommandHandler : recoit une commande, VERIFIE LES REGLES METIER, puis publie un evenement (apply).
 *  - @EventSourcingHandler : met a jour l'etat interne a partir de l'evenement.
 * Event Sourcing : l'etat n'est pas lu dans une table ; Axon le RECONSTRUIT en rejouant
 * tous les evenements de cette inscription stockes dans Axon Server.
 */
@Aggregate
public class EnrollmentAggregate {

    @AggregateIdentifier
    private String enrollmentId;
    private Long studentId;
    private Status status;

    protected EnrollmentAggregate() {
        // constructeur vide requis par Axon (pour reconstruire l'aggregate a partir des evenements)
    }

    // Commande de creation : c'est un CONSTRUCTEUR, car elle cree un nouvel aggregate
    @CommandHandler
    public EnrollmentAggregate(CreateEnrollmentCommand command) {
        if (command.studentId() == null) {
            throw new IllegalArgumentException("studentId est obligatoire");
        }
        if (command.courseName() == null || command.courseName().isBlank()) {
            throw new IllegalArgumentException("courseName est obligatoire");
        }
        apply(new EnrollmentCreatedEvent(command.enrollmentId(), command.studentId(),
                command.courseName(), LocalDate.now()));
    }

    @CommandHandler
    public void handle(AssignGradeCommand command) {
        if (status == Status.DROPPED) {
            throw new IllegalStateException("Impossible de noter une inscription annulee");
        }
        if (command.grade() == null || command.grade() < 0 || command.grade() > 20) {
            throw new IllegalArgumentException("La note doit etre comprise entre 0 et 20");
        }
        apply(new GradeAssignedEvent(enrollmentId, command.grade()));
    }

    @CommandHandler
    public void handle(CancelEnrollmentCommand command) {
        if (status == Status.DROPPED) {
            throw new IllegalStateException("Inscription deja annulee");
        }
        apply(new EnrollmentCancelledEvent(enrollmentId));
    }

    // ----- Mise a jour de l'etat a partir des evenements (aucune regle ici, seulement l'etat) -----

    @EventSourcingHandler
    public void on(EnrollmentCreatedEvent event) {
        this.enrollmentId = event.enrollmentId();
        this.studentId = event.studentId();
        this.status = Status.ACTIVE;
    }

    @EventSourcingHandler
    public void on(GradeAssignedEvent event) {
        this.status = event.grade() >= 10 ? Status.COMPLETED : Status.FAILED;
    }

    @EventSourcingHandler
    public void on(EnrollmentCancelledEvent event) {
        this.status = Status.DROPPED;
    }
}
