package osu.employee.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import osu.employee.service.EmployeeService;
import osu.employee.model.EmployeeDTO;
import osu.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(summary = "Creates an employee", description = "Creates a new employee and returns the created employee's details")
    public ResponseEntity<EmployeeDTO> createEmployee(
            @Valid @RequestBody EmployeeDTO employeeDTO,
            @AuthenticationPrincipal User authenticatedUser) {
        EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO, authenticatedUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Gets an employee", description = "Retrieves the details of an employee by their ID")
    public ResponseEntity<EmployeeDTO> getEmployee(
            @PathVariable Long id,
            @AuthenticationPrincipal User authenticatedUser) {
        EmployeeDTO employeeDTO = employeeService.getEmployee(id, authenticatedUser);
        return new ResponseEntity<>(employeeDTO, HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Gets all employees", description = "Retrieves a list of all employees")
    public ResponseEntity<Page<EmployeeDTO>> getAllEmployees(
            @AuthenticationPrincipal User authenticatedUser,
            Pageable pageable) {
        return ResponseEntity.ok(employeeService.getAllEmployees(authenticatedUser, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Updates an employee", description = "Updates the details of an existing employee by their ID")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO,
            @AuthenticationPrincipal User authenticatedUser) {
        EmployeeDTO updatedEmployeeDTO = employeeService.updateEmployee(id, employeeDTO, authenticatedUser);
        return new ResponseEntity<>(updatedEmployeeDTO, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletes an employee", description = "Deletes an employee by their ID")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable Long id,
            @AuthenticationPrincipal User authenticatedUser) {
        employeeService.deleteEmployee(id, authenticatedUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/name-search")
    @Operation(summary = "Find employees by name", description = "Retrieves employees by their first and/or last name")
    public ResponseEntity<List<EmployeeDTO>> findEmployeesByName(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @AuthenticationPrincipal User authenticatedUser) {
        List<EmployeeDTO> employees = employeeService.findEmployeesByName(firstName, lastName, authenticatedUser);
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/by-salary")
    @Operation(summary = "Get employees sorted by gross salary",
            description = "Retrieves employees sorted by gross salary in ascending or descending order")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesSortedBySalary(
            @RequestParam(defaultValue = "asc") String order,
            @AuthenticationPrincipal User authenticatedUser) {
        List<EmployeeDTO> sortedEmployees = employeeService.getEmployeesSortedBySalary(order, authenticatedUser);
        return ResponseEntity.ok(sortedEmployees);
    }
}
