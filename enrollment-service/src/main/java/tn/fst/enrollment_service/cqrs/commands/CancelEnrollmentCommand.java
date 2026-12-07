package tn.fst.enrollment_service.cqrs.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commande : annuler (abandonner) une inscription. */
public record CancelEnrollmentCommand(
        @TargetAggregateIdentifier String enrollmentId) {
}
