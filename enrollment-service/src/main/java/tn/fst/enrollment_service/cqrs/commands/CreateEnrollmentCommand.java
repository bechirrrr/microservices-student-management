package tn.fst.enrollment_service.cqrs.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/**
 * Commande : INTENTION de creer une inscription (verbe a l'imperatif).
 * @TargetAggregateIdentifier indique a Axon quel Aggregate est concerne.
 */
public record CreateEnrollmentCommand(
        @TargetAggregateIdentifier String enrollmentId,
        Long studentId,
        String courseName) {
}
