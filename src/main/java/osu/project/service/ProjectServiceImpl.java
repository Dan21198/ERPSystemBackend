package osu.project.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import osu.assignment.model.Assignment;
import osu.contract.model.Contract;
import osu.contract.repository.ContractRepository;
import osu.employee.mapper.EmployeeMapper;
import osu.employee.model.Employee;
import osu.employee.model.EmployeeDTO;
import osu.exception.RecordNotFoundException;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;
import osu.project.enums.ProjectStatus;
import osu.project.mapper.ProjectMapper;
import osu.project.model.Project;
import osu.project.model.ProjectContractDTO;
import osu.project.model.ProjectDTO;
import osu.project.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import osu.exception.BadRequestException;
import osu.exception.ForbiddenException;
import osu.user.model.User;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final PositionRepository positionRepository;
    private final ProjectMapper projectMapper;
    private final EmployeeMapper employeeMapper;
    private final ContractRepository contractRepository;
    private final ProjectFinancialService projectFinancialService;

    @Autowired
    public ProjectServiceImpl(ProjectRepository projectRepository, PositionRepository positionRepository,
                              ProjectMapper projectMapper, EmployeeMapper employeeMapper,
                              ContractRepository contractRepository, ProjectFinancialService projectFinancialService) {
        this.projectRepository = projectRepository;
        this.positionRepository = positionRepository;
        this.projectMapper = projectMapper;
        this.employeeMapper = employeeMapper;
        this.contractRepository = contractRepository;
        this.projectFinancialService = projectFinancialService;
    }

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public ProjectDTO createProject(ProjectDTO projectDTO, User authenticatedUser) {
        validateProjectDates(projectDTO);

        Project project = projectMapper.toEntity(projectDTO);

        if (project.getUsers() == null) {
            project.setUsers(new HashSet<>());
        }

        User managedUser = entityManager.merge(authenticatedUser);
        project.getUsers().add(managedUser);

        projectFinancialService.updateTotalAmountSpent(project);
        projectFinancialService.updateTotalAmountAllocated(project);

        Project savedProject = projectRepository.save(project);
        return projectMapper.toDto(savedProject);
    }

    @Override
    @Transactional
    public ProjectDTO updateProject(Long projectId, ProjectDTO projectDTO, User authenticatedUser) {
        Project existingProject = getValidatedProject(projectId, authenticatedUser);

        validateProjectDates(projectDTO);

        projectMapper.updateProjectFromDto(projectDTO, existingProject);
        fetchAndSetPositions(projectDTO, existingProject, authenticatedUser);

        projectFinancialService.updateTotalAmountSpent(existingProject);

        Project updatedProject = projectRepository.save(existingProject);
        return projectMapper.toDto(updatedProject);
    }

    @Override
    @Transactional
    public void deleteProject(Long projectId, User authenticatedUser) {
        Project projectToDelete = getValidatedProject(projectId, authenticatedUser);
        projectRepository.delete(projectToDelete);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectDTO> getProject(Long registrationNumber, User authenticatedUser) {
        return projectRepository.findById(registrationNumber)
                .filter(project -> isAccessibleTo(project, authenticatedUser))
                .map(projectMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getAllProjects(User authenticatedUser) {
        return projectRepository.findByUsersContaining(authenticatedUser)
                .stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployeesOnProject(Long projectId, User authenticatedUser) {
        Project project = getValidatedProject(projectId, authenticatedUser);

        Set<Position> positions = project.getPositions();
        Set<Employee> employees = positions.stream()
                .flatMap(position -> position.getAssignments().stream())
                .map(Assignment::getEmployee)
                .collect(Collectors.toSet());

        return employees.stream()
                .map(employeeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectContractDTO> getProjectWithContracts(Long projectId, User authenticatedUser) {
        return projectRepository.findById(projectId)
                .filter(project -> isAccessibleTo(project, authenticatedUser))
                .map(projectMapper::toProjectContractDto);
    }

    @Override
    @Transactional
    public ProjectDTO addPositionToProject(Long projectId, Long positionId, User authenticatedUser) {
        Project project = getValidatedProject(projectId, authenticatedUser);
        Position position = getPositionById(positionId, authenticatedUser);

        project.getPositions().add(position);
        position.setProject(project);

        Project updatedProject = projectRepository.save(project);
        return projectMapper.toDto(updatedProject);
    }

    @Override
    @Transactional
    public ProjectDTO removePositionFromProject(Long projectId, Long positionId, User authenticatedUser) {
        Project project = getValidatedProject(projectId, authenticatedUser);
        Position position = getPositionById(positionId, authenticatedUser);

        project.getPositions().remove(position);
        position.setProject(null);

        Project updatedProject = projectRepository.save(project);
        return projectMapper.toDto(updatedProject);
    }

    @Override
    @Transactional
    public ProjectDTO addContractToProject(Long projectId, Long contractId, User authenticatedUser) {
        Project project = getValidatedProject(projectId, authenticatedUser);
        Contract contract = getContractById(contractId, authenticatedUser);

        contract.setProject(project);
        project.getContracts().add(contract);

        projectFinancialService.synchronizeContractOrderNames(project);
        projectFinancialService.updateTotalAmountAllocated(project);

        Project updatedProject = projectRepository.save(project);
        return projectMapper.toDto(updatedProject);
    }


    @Override
    @Transactional
    public ProjectDTO removeContractFromProject(Long projectId, Long contractId, User authenticatedUser) {
        Project project = getValidatedProject(projectId, authenticatedUser);
        Contract contract = getContractById(contractId, authenticatedUser);

        project.getContracts().remove(contract);
        contract.setProject(null);

        projectFinancialService.updateTotalAmountAllocated(project);

        Project updatedProject = projectRepository.save(project);
        return projectMapper.toDto(updatedProject);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getProjectsByProjectCode(String projectCode, User authenticatedUser) {
        return projectRepository.findByUsersContainingAndProjectCodeIgnoreCase(authenticatedUser, projectCode).stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getProjectsByProjectName(String projectName, User authenticatedUser) {
        return projectRepository.findByUsersContainingAndProjectNameIgnoreCaseContaining(authenticatedUser, projectName).stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getProjectsByProjectStatus(ProjectStatus projectStatus, User authenticatedUser) {
        return projectRepository.findByUsersContainingAndProjectStatus(authenticatedUser, projectStatus).stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getAllProjectsOrderedByStartDateAsc(User authenticatedUser) {
        return projectRepository.findByUsersContainingOrderByProjectStartAsc(authenticatedUser)
                .stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getAllProjectsOrderedByStartDateDesc(User authenticatedUser) {
        return projectRepository.findByUsersContainingOrderByProjectStartDesc(authenticatedUser)
                .stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getAllProjectsOrderedByEndDateAsc(User authenticatedUser) {
        return projectRepository.findByUsersContainingOrderByProjectEndAsc(authenticatedUser)
                .stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectDTO> getAllProjectsOrderedByEndDateDesc(User authenticatedUser) {
        return projectRepository.findByUsersContainingOrderByProjectEndDesc(authenticatedUser)
                .stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }

    private Project getValidatedProject(Long projectId, User authenticatedUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RecordNotFoundException("Project not found with id: " + projectId));

        if (!isAccessibleTo(project, authenticatedUser)) {
            throw new RecordNotFoundException("Unauthorized access to project");
        }
        return project;
    }

    private boolean isAccessibleTo(Project project, User authenticatedUser) {
        Long authenticatedUserId = authenticatedUser.getId();
        return authenticatedUserId != null && project.getUsers() != null
                && project.getUsers().stream()
                .anyMatch(projectUser -> Objects.equals(projectUser.getId(), authenticatedUserId));
    }

    private Position getPositionById(Long positionId, User authenticatedUser) {
        return positionRepository.findByIdAndCreatedBy(positionId, authenticatedUser)
                .orElseThrow(() -> new ForbiddenException("Position is not owned by the authenticated user"));
    }

    private Contract getContractById(Long contractId, User authenticatedUser) {
        return contractRepository.findByIdAndCreatedBy(contractId, authenticatedUser)
                .orElseThrow(() -> new ForbiddenException("Contract is not owned by the authenticated user"));
    }

    private void fetchAndSetPositions(ProjectDTO projectDTO, Project existingProject, User authenticatedUser) {
        if (projectDTO.getPositions() != null && !projectDTO.getPositions().isEmpty()) {
            Set<Position> newPositions = projectDTO.getPositions().stream()
                    .map(positionDTO -> positionRepository.findByIdAndCreatedBy(positionDTO.getId(), authenticatedUser)
                            .orElseThrow(() -> new RecordNotFoundException(
                                    "Position with ID " + positionDTO.getId() + " not found")))
                    .collect(Collectors.toSet());
            existingProject.setPositions(newPositions);
        }
    }

    private void validateProjectDates(ProjectDTO projectDTO) {
        if (!Objects.equals(projectDTO.getProjectStatus(), ProjectStatus.SUSTAINABILITY.toString())) {
            if (projectDTO.getProjectStart() == null) {
                throw new BadRequestException("Project start date is required for status: "
                        + projectDTO.getProjectStatus());
            }
            if (projectDTO.getProjectEnd() == null) {
                throw new BadRequestException("Project end date is required for status: "
                        + projectDTO.getProjectStatus());
            }
        }
    }
}