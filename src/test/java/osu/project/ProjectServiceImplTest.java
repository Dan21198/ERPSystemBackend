package osu.project;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import osu.contract.repository.ContractRepository;
import osu.employee.mapper.EmployeeMapper;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;
import osu.project.mapper.ProjectMapper;
import osu.project.model.Project;
import osu.project.model.ProjectDTO;
import osu.project.repository.ProjectRepository;
import osu.project.service.ProjectFinancialService;
import osu.project.service.ProjectServiceImpl;
import osu.user.model.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {
    @Mock ProjectRepository projectRepository;
    @Mock PositionRepository positionRepository;
    @Mock ProjectMapper projectMapper;
    @Mock EmployeeMapper employeeMapper;
    @Mock ContractRepository contractRepository;
    @Mock ProjectFinancialService financialService;
    @Mock EntityManager entityManager;

    private ProjectServiceImpl service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new ProjectServiceImpl(projectRepository, positionRepository, projectMapper,
                employeeMapper, contractRepository, financialService);
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
        owner = new User();
        owner.setId(1L);
        owner.setProjects(Set.of());
        lenient().when(entityManager.merge(owner)).thenReturn(owner);
    }

    @Test
    void getAllProjectsUsesAuthenticatedUserMembership() {
        Project project = new Project();
        ProjectDTO dto = new ProjectDTO();
        when(projectRepository.findByUsersContaining(owner)).thenReturn(List.of(project));
        when(projectMapper.toDto(project)).thenReturn(dto);

        assertEquals(List.of(dto), service.getAllProjects(owner));
    }

    @Test
    void addPositionEnforcesProjectOwnership() {
        Project project = new Project();
        project.setUsers(Set.of(owner));
        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));

        Position position = new Position();
        position.setId(2L);
        position.setCreatedBy(owner);
        when(positionRepository.findByIdAndCreatedBy(2L, owner)).thenReturn(Optional.of(position));
        when(projectRepository.save(project)).thenReturn(project);
        ProjectDTO dto = new ProjectDTO();
        when(projectMapper.toDto(project)).thenReturn(dto);

        assertSame(dto, service.addPositionToProject(1L, 2L, owner));
        assertTrue(project.getPositions().contains(position));
        assertSame(project, position.getProject());
    }

    @Test
    void removePositionClearsBothRelationships() {
        Position position = new Position();
        position.setId(2L);
        position.setCreatedBy(owner);
        Project project = new Project();
        project.setUsers(Set.of(owner));
        project.setPositions(Set.of(position));
        position.setProject(project);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(positionRepository.findByIdAndCreatedBy(2L, owner)).thenReturn(Optional.of(position));
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMapper.toDto(project)).thenReturn(new ProjectDTO());

        service.removePositionFromProject(1L, 2L, owner);

        assertFalse(project.getPositions().contains(position));
        assertNull(position.getProject());
    }

    @Test
    void getProjectReturnsEmptyForMissingProject() {
        when(projectRepository.findById(404L)).thenReturn(Optional.empty());

        assertTrue(service.getProject(404L, owner).isEmpty());
    }

    @Test
    void getProjectChecksMembershipByUserIdWithoutMergingAuthenticatedUser() {
        Project project = new Project();
        project.setUsers(Set.of(owner));
        ProjectDTO dto = new ProjectDTO();
        User detachedOwner = new User();
        detachedOwner.setId(owner.getId());

        when(projectRepository.findById(1L)).thenReturn(Optional.of(project));
        when(projectMapper.toDto(project)).thenReturn(dto);

        assertSame(dto, service.getProject(1L, detachedOwner).orElseThrow());
        verify(entityManager, never()).merge(detachedOwner);
    }

    @Test
    void projectSearchReturnsMappedResults() {
        Project project = new Project();
        ProjectDTO dto = new ProjectDTO();
        when(projectRepository.findByUsersContainingAndProjectCodeIgnoreCase(owner, "ABC")).thenReturn(List.of(project));
        when(projectMapper.toDto(project)).thenReturn(dto);

        assertEquals(List.of(dto), service.getProjectsByProjectCode("ABC", owner));
    }
}
