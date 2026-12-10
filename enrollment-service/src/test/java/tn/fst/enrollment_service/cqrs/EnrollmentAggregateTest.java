package tn.fst.enrollment_service.cqrs;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.fst.enrollment_service.cqrs.aggregate.EnrollmentAggregate;
import tn.fst.enrollment_service.cqrs.commands.AssignGradeCommand;
import tn.fst.enrollment_service.cqrs.commands.CancelEnrollmentCommand;
import tn.fst.enrollment_service.cqrs.commands.CreateEnrollmentCommand;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCancelledEvent;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCreatedEvent;
import tn.fst.enrollment_service.cqrs.events.GradeAssignedEvent;

import java.time.LocalDate;

/**
 * Tests de l'Aggregate CQRS avec AggregateTestFixture d'Axon, sans Axon Server ni base :
 *   given(evenements passes)  ->  when(commande)  ->  expect(evenements publies ou exception)
 * On teste ainsi directement les REGLES METIER.
 */
class EnrollmentAggregateTest {

    private static final String ID = "enrollment-1";
    private static final LocalDate DATE = LocalDate.of(2026, 12, 1);

    private FixtureConfiguration<EnrollmentAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(EnrollmentAggregate.class);
    }

    @Test
    void createEnrollmentPublishesCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateEnrollmentCommand(ID, 1L, "Microservices"))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(org.axonframework.test.matchers.Matchers.exactSequenceOf(
                        org.axonframework.test.matchers.Matchers.messageWithPayload(
                                org.hamcrest.Matchers.instanceOf(EnrollmentCreatedEvent.class)),
                        org.axonframework.test.matchers.Matchers.andNoMore()));
    }

    @Test
    void createEnrollmentWithoutCourseIsRejected() {
        fixture.givenNoPriorActivity()
                .when(new CreateEnrollmentCommand(ID, 1L, " "))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void assignValidGradePublishesGradeAssignedEvent() {
        fixture.given(new EnrollmentCreatedEvent(ID, 1L, "Microservices", DATE))
                .when(new AssignGradeCommand(ID, 16.0))
                .expectEvents(new GradeAssignedEvent(ID, 16.0));
    }

    @Test
    void gradeAbove20IsRejected() {
        fixture.given(new EnrollmentCreatedEvent(ID, 1L, "Microservices", DATE))
                .when(new AssignGradeCommand(ID, 25.0))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void cancelledEnrollmentCannotBeGraded() {
        fixture.given(new EnrollmentCreatedEvent(ID, 1L, "Microservices", DATE),
                        new EnrollmentCancelledEvent(ID))
                .when(new AssignGradeCommand(ID, 12.0))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void enrollmentCannotBeCancelledTwice() {
        fixture.given(new EnrollmentCreatedEvent(ID, 1L, "Microservices", DATE),
                        new EnrollmentCancelledEvent(ID))
                .when(new CancelEnrollmentCommand(ID))
                .expectException(IllegalStateException.class);
    }

    @Test
    void cancelActiveEnrollmentPublishesCancelledEvent() {
        fixture.given(new EnrollmentCreatedEvent(ID, 1L, "Microservices", DATE))
                .when(new CancelEnrollmentCommand(ID))
                .expectEvents(new EnrollmentCancelledEvent(ID));
    }
}
