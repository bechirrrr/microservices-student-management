package tn.fst.department_service.controllers;

import org.springframework.web.bind.annotation.*;
import tn.fst.department_service.dto.DepartmentRequest;
import tn.fst.department_service.entities.Department;
import tn.fst.department_service.services.DepartmentService;

import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public List<Department> getAll() {
        return departmentService.getAll();
    }

    // Endpoint appele par student-service (OpenFeign)
    @GetMapping("/{id}")
    public Department getById(@PathVariable Long id) {
        return departmentService.getById(id);
    }

    @PostMapping
    public Department create(@RequestBody DepartmentRequest request) {
        return departmentService.save(request.toEntity());
    }

    @PutMapping("/{id}")
    public Department update(@PathVariable Long id, @RequestBody DepartmentRequest request) {
        Department department = request.toEntity();
        department.setIdDepartment(id);
        return departmentService.save(department);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        departmentService.delete(id);
    }
}
