package tn.fst.enrollment_service.cqrs.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

/** Commande : attribuer une note (sur 20) a une inscription existante. */
public record AssignGradeCommand(
        @TargetAggregateIdentifier String enrollmentId,
        Double grade) {
}
