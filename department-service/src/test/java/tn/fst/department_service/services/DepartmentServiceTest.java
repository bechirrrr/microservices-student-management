package tn.fst.department_service.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.fst.department_service.entities.Department;
import tn.fst.department_service.repositories.DepartmentRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @InjectMocks
    private DepartmentService departmentService;

    private Department informatique() {
        return new Department(1L, "Informatique", "Bloc A", "71000000", "Dr. Ben Ali");
    }

    @Test
    void getAllReturnsRepositoryContent() {
        when(departmentRepository.findAll()).thenReturn(List.of(informatique()));
        assertEquals(1, departmentService.getAll().size());
    }

    @Test
    void getByIdReturnsDepartment() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(informatique()));
        assertEquals("Informatique", departmentService.getById(1L).getName());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> departmentService.getById(99L));
    }

    @Test
    void saveAndDeleteUseTheRepository() {
        Department d = informatique();
        when(departmentRepository.save(d)).thenReturn(d);

        assertSame(d, departmentService.save(d));
        departmentService.delete(1L);
        verify(departmentRepository).deleteById(1L);
    }
}
