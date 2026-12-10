package tn.fst.department_service.dto;

import org.junit.jupiter.api.Test;
import tn.fst.department_service.entities.Department;

import static org.junit.jupiter.api.Assertions.*;

class DepartmentRequestTest {

    @Test
    void toEntityCopiesAllowedFieldsOnly() {
        Department department = new DepartmentRequest("Informatique", "Bloc A", "71000000", "Dr. Ben Ali").toEntity();

        assertNull(department.getIdDepartment());
        assertEquals("Informatique", department.getName());
        assertEquals("Bloc A", department.getLocation());
        assertEquals("71000000", department.getPhone());
        assertEquals("Dr. Ben Ali", department.getHead());
    }
}
