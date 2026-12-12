package tn.fst.enrollment_service.cqrs;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCancelledEvent;
import tn.fst.enrollment_service.cqrs.events.EnrollmentCreatedEvent;
import tn.fst.enrollment_service.cqrs.events.GradeAssignedEvent;
import tn.fst.enrollment_service.cqrs.projection.EnrollmentProjection;
import tn.fst.enrollment_service.cqrs.projection.EnrollmentView;
import tn.fst.enrollment_service.cqrs.projection.EnrollmentViewRepository;
import tn.fst.enrollment_service.cqrs.queries.GetAllEnrollmentsQuery;
import tn.fst.enrollment_service.cqrs.queries.GetEnrollmentByIdQuery;
import tn.fst.enrollment_service.cqrs.queries.GetEnrollmentsByStudentQuery;
import tn.fst.enrollment_service.entities.Status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests du cote LECTURE du CQRS : les evenements mettent a jour la vue, les requetes la lisent. */
@ExtendWith(MockitoExtension.class)
class EnrollmentProjectionTest {

    private static final String ID = "enrollment-1";

    @Mock
    private EnrollmentViewRepository repository;
    @InjectMocks
    private EnrollmentProjection projection;

    private EnrollmentView activeView() {
        return new EnrollmentView(ID, 1L, "Microservices", LocalDate.of(2026, 12, 1), null, Status.ACTIVE);
    }

    @Test
    void createdEventInsertsAnActiveView() {
        projection.on(new EnrollmentCreatedEvent(ID, 1L, "Microservices", LocalDate.of(2026, 12, 1)));

        ArgumentCaptor<EnrollmentView> saved = ArgumentCaptor.forClass(EnrollmentView.class);
        verify(repository).save(saved.capture());
        assertEquals(ID, saved.getValue().getEnrollmentId());
        assertEquals(Status.ACTIVE, saved.getValue().getStatus());
    }

    @Test
    void passingGradeMarksEnrollmentCompleted() {
        EnrollmentView view = activeView();
        when(repository.findById(ID)).thenReturn(Optional.of(view));

        projection.on(new GradeAssignedEvent(ID, 16.0));

        assertEquals(16.0, view.getGrade());
        assertEquals(Status.COMPLETED, view.getStatus());
        verify(repository).save(view);
    }

    @Test
    void failingGradeMarksEnrollmentFailed() {
        EnrollmentView view = activeView();
        when(repository.findById(ID)).thenReturn(Optional.of(view));

        projection.on(new GradeAssignedEvent(ID, 8.0));

        assertEquals(Status.FAILED, view.getStatus());
    }

    @Test
    void cancelledEventMarksEnrollmentDropped() {
        EnrollmentView view = activeView();
        when(repository.findById(ID)).thenReturn(Optional.of(view));

        projection.on(new EnrollmentCancelledEvent(ID));

        assertEquals(Status.DROPPED, view.getStatus());
    }

    @Test
    void queryHandlersReadTheView() {
        EnrollmentView view = activeView();
        when(repository.findById(ID)).thenReturn(Optional.of(view));
        when(repository.findAll()).thenReturn(List.of(view));
        when(repository.findByStudentId(1L)).thenReturn(List.of(view));

        assertSame(view, projection.handle(new GetEnrollmentByIdQuery(ID)));
        assertEquals(1, projection.handle(new GetAllEnrollmentsQuery()).items().size());
        assertEquals(1, projection.handle(new GetEnrollmentsByStudentQuery(1L)).items().size());
    }

    @Test
    void unknownIdReturnsNull() {
        when(repository.findById("unknown")).thenReturn(Optional.empty());
        assertNull(projection.handle(new GetEnrollmentByIdQuery("unknown")));
    }
}
