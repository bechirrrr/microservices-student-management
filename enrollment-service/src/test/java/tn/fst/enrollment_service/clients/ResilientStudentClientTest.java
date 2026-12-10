package tn.fst.enrollment_service.clients;

import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.ConnectException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests du client resilient. Sans Spring, les annotations @Retry / @CircuitBreaker ne s'appliquent pas :
 * on teste donc separement l'appel normal et la methode de FALLBACK.
 */
@ExtendWith(MockitoExtension.class)
class ResilientStudentClientTest {

    @Mock
    private StudentClient studentClient;
    @InjectMocks
    private ResilientStudentClient resilientClient;

    @Test
    void getStudentDelegatesToFeignClient() {
        StudentDTO bechir = new StudentDTO(1L, "Bechir", "Marweni", null, null, null, null);
        when(studentClient.getStudentById(1L)).thenReturn(bechir);

        assertSame(bechir, resilientClient.getStudent(1L));
    }

    @Test
    void fallbackReturnsUnavailableStudentWhenServiceIsDown() {
        StudentDTO result = resilientClient.studentFallback(1L, new ConnectException("Connection refused"));

        assertEquals(1L, result.idStudent());
        assertEquals("Indisponible", result.firstName());
        assertTrue(ResilientStudentClient.isFallback(result));
    }

    @Test
    void fallbackDoesNotHideA404() {
        FeignException.NotFound notFound = mock(FeignException.NotFound.class);

        // Un etudiant inexistant n'est pas une panne : l'erreur 404 doit remonter
        assertThrows(FeignException.NotFound.class, () -> resilientClient.studentFallback(99L, notFound));
    }

    @Test
    void isFallbackDistinguishesRealStudents() {
        assertFalse(ResilientStudentClient.isFallback(new StudentDTO(1L, "Bechir", "M", null, null, null, null)));
        assertFalse(ResilientStudentClient.isFallback(null));
    }
}
