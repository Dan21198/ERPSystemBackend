package osu.assignment.service;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import osu.assignment.model.AssignmentDTO;
import osu.assignment.mapper.AssignmentMapper;
import osu.assignment.model.Assignment;
import osu.assignment.repository.AssignmentRepository;
import osu.employee.repository.EmployeeRepository;
import osu.employee.model.Employee;
import osu.employee.model.Employee;
import osu.employee.service.EmployeeSalaryUpdater;
import osu.exception.BadRequestException;
import osu.exception.ForbiddenException;
import osu.exception.RecordNotFoundException;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;
import osu.position.service.PositionCalculationService;
import osu.project.service.ProjectFinancialService;
import osu.tariff.repository.TariffRepository;
import osu.user.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class AssignmentServiceImpl implements AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final AssignmentMapper assignmentMapper;
    private final TariffRepository tariffRepository;
    private final PositionRepository positionRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeSalaryUpdater salaryUpdater;
    private final EntityManager entityManager;
    private final PositionCalculationService positionCalculationService;
    private final ProjectFinancialService projectFinancialService;

    @Autowired
    public AssignmentServiceImpl(AssignmentRepository assignmentRepository,
                                 AssignmentMapper assignmentMapper,
                                 TariffRepository tariffRepository,
                                 PositionRepository positionRepository,
                                 EmployeeRepository employeeRepository,
                                 EmployeeSalaryUpdater salaryUpdater,
                                 EntityManager entityManager, PositionCalculationService positionCalculationService,
                                 ProjectFinancialService projectFinancialService) {
        this.assignmentRepository = assignmentRepository;
        this.assignmentMapper = assignmentMapper;
        this.tariffRepository = tariffRepository;
        this.positionRepository = positionRepository;
        this.employeeRepository = employeeRepository;
        this.salaryUpdater = salaryUpdater;
        this.entityManager = entityManager;
        this.positionCalculationService = positionCalculationService;
        this.projectFinancialService = projectFinancialService;
    }

    @Override
    @Transactional
    public AssignmentDTO createAssignment(AssignmentDTO assignmentDTO, User authenticatedUser) {
        Assignment assignment = assignmentMapper.toEntity(assignmentDTO);
        validateAndSetReferences(assignment, assignmentDTO, authenticatedUser);
        assignment.setCreatedBy(authenticatedUser);
        AssignmentDatePolicy.updateActiveStatus(assignment);
        Assignment createdAssignment = assignmentRepository.save(assignment);
        entityManager.flush();
        recalculatePositionAndProject(createdAssignment.getPosition());
        if (createdAssignment.getEmployee() != null) {
            salaryUpdater.updateEmployeeSalary(createdAssignment.getEmployee());
        }
        return assignmentMapper.toDTO(createdAssignment);
    }

    @Override
    @Transactional
    public AssignmentDTO updateAssignment(Long id, AssignmentDTO assignmentDTO, User authenticatedUser) {
        User managedUser = entityManager.merge(authenticatedUser);
        Hibernate.initialize(managedUser.getProjects());

        Assignment existingAssignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Assignment not found"));

        Position oldPosition = existingAssignment.getPosition();

        if (!existingAssignment.getCreatedBy().equals(authenticatedUser)) {
            throw new ForbiddenException("You can only update assignments you created");
        }

        validateAndSetReferences(existingAssignment, assignmentDTO, authenticatedUser);
        assignmentMapper.updateEntityFromDTO(assignmentDTO, existingAssignment);
        updateActiveStatusBasedOnDates(existingAssignment);

        Assignment updatedAssignment = assignmentRepository.save(existingAssignment);
        entityManager.flush();

        if (updatedAssignment.getEmployee() != null) {
            salaryUpdater.updateEmployeeSalary(updatedAssignment.getEmployee());
        }
        recalculatePositionAndProject(oldPosition);
        recalculatePositionAndProject(updatedAssignment.getPosition());

        return assignmentMapper.toDTO(updatedAssignment);
    }

    private void validateAndSetReferences(Assignment assignment, AssignmentDTO dto, User authenticatedUser) {
        if (dto.getEmployeeId() == null || dto.getPositionId() == null || dto.getTariffId() == null) {
            throw new BadRequestException("Employee, position and tariff are required");
        }

        Employee employee = employeeRepository.findByIdAndCreatedBy(dto.getEmployeeId(), authenticatedUser)
                .orElseThrow(() -> new ForbiddenException("Employee is not owned by the authenticated user"));
        Position position = positionRepository.findByIdAndCreatedBy(dto.getPositionId(), authenticatedUser)
                .orElseThrow(() -> new ForbiddenException("Position is not owned by the authenticated user"));
        osu.tariff.model.Tariff tariff = tariffRepository.findByIdAndCreatedBy(dto.getTariffId(), authenticatedUser)
                .orElseThrow(() -> new ForbiddenException("Tariff is not owned by the authenticated user"));

        assignment.setEmployee(employee);
        assignment.setPosition(position);
        assignment.setTariff(tariff);
    }

    private void updateActiveStatusBasedOnDates(Assignment existingAssignment) {
        AssignmentDatePolicy.updateActiveStatus(existingAssignment);
    }

    @Override
    @Transactional
    public void deleteAssignment(Long id, User authenticatedUser) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Assignment not found"));

        if (!assignment.getCreatedBy().equals(authenticatedUser)) {
            throw new ForbiddenException("You can only delete assignments you created");
        }

        Employee deletedEmployee = assignment.getEmployee();
        assignmentRepository.delete(assignment);
        entityManager.flush();

        if (deletedEmployee != null) {
            salaryUpdater.updateEmployeeSalary(deletedEmployee);
        }
        recalculatePositionAndProject(assignment.getPosition());
    }

    @Override
    @Transactional
    public AssignmentDTO getAssignmentById(Long id, User authenticatedUser) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Assignment not found"));

        if (!Objects.equals(assignment.getCreatedBy().getId(), authenticatedUser.getId())) {
            throw new ForbiddenException("You can only view assignments you created");
        }

        return assignmentMapper.toDTO(assignment);
    }

    @Override
    public Page<AssignmentDTO> getAllAssignments(User authenticatedUser, Pageable pageable) {
        return assignmentRepository.findByCreatedBy(authenticatedUser, pageable)
                .map(assignmentMapper::toDTO);
    }

    @Override
    @Transactional
    public List<AssignmentDTO> getAllAssignments(User authenticatedUser) {
        User managedUser = entityManager.merge(authenticatedUser);
        Hibernate.initialize(managedUser.getProjects());

        List<Assignment> assignments = assignmentRepository.findByCreatedBy(managedUser);
        return assignments.stream()
                .map(assignmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AssignmentDTO assignTariffAndEmployeeToPosition(AssignmentDTO assignmentDTO, User authenticatedUser) {
        Assignment assignment = assignmentMapper.toEntity(assignmentDTO, employeeRepository, positionRepository,
                tariffRepository);
        validateAndSetReferences(assignment, assignmentDTO, authenticatedUser);
        assignment.setCreatedBy(authenticatedUser);

        assignment.setStartDate(assignmentDTO.getStartDate());
        assignment.setEndDate(assignmentDTO.getEndDate());
        assignment.setAllocatedTimePercentage(assignmentDTO.getAllocatedTimePercentage());
        AssignmentDatePolicy.updateActiveStatus(assignment);

        return getAssignmentDTO(assignment);
    }

    @Override
    @Transactional
    public AssignmentDTO deactivateAssignment(Long id, User authenticatedUser) {
        User managedUser = entityManager.merge(authenticatedUser);
        Hibernate.initialize(managedUser.getProjects());

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Assignment not found"));

        if (!assignment.getCreatedBy().equals(managedUser)) {
            throw new ForbiddenException("You can only deactivate assignments you created");
        }

        assignment.setEndDate(LocalDate.now());
        assignment.setActive(false);
        return getAssignmentDTO(assignment);
    }


    private void recalculatePositionAndProject(Position position) {
        if (position == null) {
            return;
        }
        positionCalculationService.updateTotalAmountSpent(position);
        positionRepository.save(position);
        if (position.getProject() != null) {
            projectFinancialService.updateTotalAmountSpent(position.getProject());
        }
    }

    private AssignmentDTO getAssignmentDTO(Assignment assignment) {
        Assignment createdAssignment = assignmentRepository.save(assignment);

        Position position = assignment.getPosition();
        positionCalculationService.updateTotalAmountSpent(position);
        projectFinancialService.updateTotalAmountSpent(position.getProject());
        positionRepository.save(position);

        if (assignment.getEmployee() != null) {
            salaryUpdater.updateEmployeeSalary(assignment.getEmployee());
        }

        return assignmentMapper.toDTO(createdAssignment);
    }
}