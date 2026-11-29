package osu.employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.assignment.model.Assignment;
import osu.assignment.model.AssignmentDTO;
import osu.assignment.repository.AssignmentRepository;
import osu.employee.mapper.EmployeeMapper;
import osu.employee.model.Employee;
import osu.employee.model.EmployeeDTO;
import osu.employee.repository.EmployeeRepository;
import osu.employee.service.EmployeeSalaryUpdater;
import osu.employee.service.EmployeeServiceImpl;
import osu.exception.BadRequestException;
import osu.exception.ForbiddenException;
import osu.exception.RecordNotFoundException;
import osu.position.repository.PositionRepository;
import osu.tariff.repository.TariffRepository;
import osu.user.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {
    @Mock EmployeeRepository employeeRepository;
    @Mock AssignmentRepository assignmentRepository;
    @Mock EmployeeMapper employeeMapper;
    @Mock PositionRepository positionRepository;
    @Mock TariffRepository tariffRepository;
    @Mock EmployeeSalaryUpdater salaryUpdater;

    private EmployeeServiceImpl service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new EmployeeServiceImpl(employeeRepository, assignmentRepository, employeeMapper,
                positionRepository, tariffRepository, salaryUpdater);
        owner = new User();
        owner.setId(1L);
    }

    @Test
    void createsEmployeeAndItsAssignmentsAtomicallyFromTheServiceUseCase() {
        EmployeeDTO dto = new EmployeeDTO();
        AssignmentDTO assignmentDto = new AssignmentDTO();
        assignmentDto.setStartDate(LocalDate.now().minusDays(1));
        assignmentDto.setEndDate(LocalDate.now());
        dto.setAssignments(Set.of(assignmentDto));

        Employee employee = new Employee();
        Assignment assignment = new Assignment();
        assignment.setStartDate(assignmentDto.getStartDate());
        assignment.setEndDate(assignmentDto.getEndDate());

        when(employeeMapper.toEntity(dto)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toAssignmentEntity(assignmentDto)).thenReturn(assignment);
        when(employeeMapper.toDto(employee)).thenReturn(dto);

        EmployeeDTO result = service.createEmployee(dto, owner);

        assertSame(dto, result);
        assertSame(owner, employee.getCreatedBy());
        assertSame(employee, assignment.getEmployee());
        assertSame(owner, assignment.getCreatedBy());
        assertTrue(assignment.isActive());
        verify(assignmentRepository).saveAll(anySet());
        verify(salaryUpdater).updateEmployeeSalary(employee);
    }

    @Test
    void rejectsInvalidNestedAssignmentDates() {
        EmployeeDTO dto = new EmployeeDTO();
        AssignmentDTO assignmentDto = new AssignmentDTO();
        assignmentDto.setStartDate(LocalDate.now().plusDays(1));
        assignmentDto.setEndDate(LocalDate.now());
        dto.setAssignments(Set.of(assignmentDto));

        Employee employee = new Employee();
        Assignment assignment = new Assignment();
        assignment.setStartDate(assignmentDto.getStartDate());
        assignment.setEndDate(assignmentDto.getEndDate());

        when(employeeMapper.toEntity(dto)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toAssignmentEntity(assignmentDto)).thenReturn(assignment);

        assertThrows(BadRequestException.class, () -> service.createEmployee(dto, owner));
        verify(assignmentRepository, never()).saveAll(anySet());
    }

    @Test
    void rejectsForeignPositionInNestedAssignment() {
        EmployeeDTO dto = new EmployeeDTO();
        AssignmentDTO assignmentDto = new AssignmentDTO();
        assignmentDto.setStartDate(LocalDate.now());
        assignmentDto.setEndDate(LocalDate.now());
        assignmentDto.setPositionId(99L);
        dto.setAssignments(Set.of(assignmentDto));

        Employee employee = new Employee();
        Assignment assignment = new Assignment();
        assignment.setStartDate(assignmentDto.getStartDate());
        assignment.setEndDate(assignmentDto.getEndDate());

        when(employeeMapper.toEntity(dto)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toAssignmentEntity(assignmentDto)).thenReturn(assignment);
        when(positionRepository.findByIdAndCreatedBy(99L, owner)).thenReturn(Optional.empty());

        assertThrows(ForbiddenException.class, () -> service.createEmployee(dto, owner));
        verify(assignmentRepository, never()).saveAll(anySet());
    }

    @Test
    void getEmployeeEnforcesOwnership() {
        Employee employee = new Employee();
        employee.setCreatedBy(owner);
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));

        assertThrows(ForbiddenException.class, () -> service.getEmployee(10L, new User()));
    }

    @Test
    void findEmployeesRequiresANameFilter() {
        assertThrows(BadRequestException.class,
                () -> service.findEmployeesByName(null, null, owner));
    }

    @Test
    void returnsEmployeesCreatedByTheAuthenticatedUser() {
        Employee employee = new Employee();
        EmployeeDTO dto = new EmployeeDTO();
        when(employeeRepository.findByCreatedBy(owner)).thenReturn(List.of(employee));
        when(employeeMapper.toDto(employee)).thenReturn(dto);

        assertEquals(List.of(dto), service.getAllEmployees(owner));
    }

    @Test
    void updateRejectsMissingEmployee() {
        when(employeeRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(RecordNotFoundException.class,
                () -> service.updateEmployee(404L, new EmployeeDTO(), owner));
    }
}
