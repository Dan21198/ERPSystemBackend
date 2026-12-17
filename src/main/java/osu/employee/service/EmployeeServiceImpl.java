package osu.employee.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import osu.assignment.model.Assignment;
import osu.assignment.repository.AssignmentRepository;
import osu.assignment.service.AssignmentDatePolicy;
import osu.employee.model.Employee;
import osu.employee.model.EmployeeDTO;
import osu.employee.mapper.EmployeeMapper;
import osu.employee.repository.EmployeeRepository;
import osu.exception.BadRequestException;
import osu.exception.ForbiddenException;
import osu.exception.RecordNotFoundException;
import osu.position.repository.PositionRepository;
import osu.tariff.repository.TariffRepository;
import osu.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AssignmentRepository assignmentRepository;
    private final EmployeeMapper employeeMapper;
    private final PositionRepository positionRepository;
    private final TariffRepository tariffRepository;
    private final EmployeeSalaryUpdater salaryUpdater;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               AssignmentRepository assignmentRepository,
                               EmployeeMapper employeeMapper,
                               PositionRepository positionRepository,
                               TariffRepository tariffRepository,
                               EmployeeSalaryUpdater salaryUpdater) {
        this.employeeRepository = employeeRepository;
        this.assignmentRepository = assignmentRepository;
        this.employeeMapper = employeeMapper;
        this.positionRepository = positionRepository;
        this.tariffRepository = tariffRepository;
        this.salaryUpdater = salaryUpdater;
    }

    @Override
    @Transactional
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO, User authenticatedUser) {
        Employee employee = employeeMapper.toEntity(employeeDTO);
        employee.setCreatedBy(authenticatedUser);
        Employee savedEmployee = employeeRepository.save(employee);

        if (employeeDTO.getAssignments() != null) {
            Set<Assignment> assignments = buildAssignments(employeeDTO, savedEmployee, authenticatedUser);
            savedEmployee.setAssignments(assignments);
            assignmentRepository.saveAll(assignments);
            assignmentRepository.flush();

            salaryUpdater.updateEmployeeSalary(savedEmployee);
        }

        return employeeMapper.toDto(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployee(Long personalNumber, User authenticatedUser) {
        Employee employee = employeeRepository.findById(personalNumber)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found"));

        if (!Objects.equals(employee.getCreatedBy().getId(), authenticatedUser.getId())) {
            throw new ForbiddenException("Unauthorized access to employee data");
        }

        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDTO> getAllEmployees(User authenticatedUser, Pageable pageable) {
        return employeeRepository.findByCreatedBy(authenticatedUser, pageable)
                .map(employeeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees(User authenticatedUser) {
        List<Employee> employees = employeeRepository.findByCreatedBy(authenticatedUser);

        return employees.stream()
                .map(employeeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeDTO updateEmployee(Long personalNumber, EmployeeDTO employeeDTO, User authenticatedUser) {
        Employee existingEmployee = employeeRepository.findById(personalNumber)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found"));

        if (!existingEmployee.getCreatedBy().equals(authenticatedUser)) {
            throw new ForbiddenException("You don't have permission to update this employee");
        }

        employeeMapper.updateEmployeeFromDto(employeeDTO, existingEmployee);

        if (employeeDTO.getAssignments() != null) {
            assignmentRepository.deleteByEmployee(existingEmployee);

            Set<Assignment> assignments = buildAssignments(employeeDTO, existingEmployee, authenticatedUser);
            existingEmployee.setAssignments(assignments);
            assignmentRepository.saveAll(assignments);
            assignmentRepository.flush();
        }

        salaryUpdater.updateEmployeeSalary(existingEmployee);
        return employeeMapper.toDto(existingEmployee);
    }

    private Set<Assignment> buildAssignments(EmployeeDTO employeeDTO, Employee employee, User authenticatedUser) {
        return employeeDTO.getAssignments().stream()
                .map(assignmentDTO -> {
                    Assignment assignment = employeeMapper.toAssignmentEntity(assignmentDTO);

                    if (assignmentDTO.getPositionId() != null) {
                        assignment.setPosition(positionRepository.findByIdAndCreatedBy(
                                        assignmentDTO.getPositionId(), authenticatedUser)
                                .orElseThrow(() -> new ForbiddenException("Position is not owned by the authenticated user")));
                    }
                    if (assignmentDTO.getTariffId() != null) {
                        assignment.setTariff(tariffRepository.findByIdAndCreatedBy(
                                        assignmentDTO.getTariffId(), authenticatedUser)
                                .orElseThrow(() -> new ForbiddenException("Tariff is not owned by the authenticated user")));
                    }

                    assignment.setEmployee(employee);
                    assignment.setCreatedBy(authenticatedUser);

                    AssignmentDatePolicy.updateActiveStatus(assignment);
                    return assignment;
                })
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void deleteEmployee(Long personalNumber, User authenticatedUser) {
        Employee employee = employeeRepository.findById(personalNumber)
                .orElseThrow(() -> new RecordNotFoundException("Employee not found"));

        if (!employee.getCreatedBy().equals(authenticatedUser)) {
            throw new ForbiddenException("You don't have permission to delete this employee");
        }

        employeeRepository.deleteById(personalNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> findEmployeesByName(String firstName, String lastName, User authenticatedUser) {
        if (firstName == null && lastName == null) {
            throw new BadRequestException("At least one of firstName or lastName must be provided.");
        }

        List<Employee> employees = employeeRepository
                .findByCreatedByAndFirstNameContainingOrLastNameContaining(
                        authenticatedUser,
                        firstName,
                        lastName
                );

        return employees.stream()
                .map(employeeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getEmployeesSortedBySalary(String order, User authenticatedUser) {
        List<Employee> employees;
        if ("desc".equalsIgnoreCase(order)) {
            employees = employeeRepository.findByCreatedByOrderByGrossSalaryDesc(authenticatedUser);
        } else {
            employees = employeeRepository.findByCreatedByOrderByGrossSalaryAsc(authenticatedUser);
        }
        return employees.stream()
                .map(employeeMapper::toDto)
                .collect(Collectors.toList());
    }
}