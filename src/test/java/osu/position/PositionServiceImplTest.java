package osu.position;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.employee.mapper.EmployeeMapper;
import osu.exception.RecordNotFoundException;
import osu.position.mapper.PositionMapper;
import osu.position.model.Position;
import osu.position.model.PositionDTO;
import osu.position.repository.PositionRepository;
import osu.position.service.PositionServiceImpl;
import osu.project.model.Project;
import osu.project.repository.ProjectRepository;
import osu.user.model.User;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PositionServiceImplTest {
    @Mock PositionRepository positionRepository;
    @Mock PositionMapper positionMapper;
    @Mock EmployeeMapper employeeMapper;
    @Mock ProjectRepository projectRepository;
    private PositionServiceImpl service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new PositionServiceImpl(positionRepository, positionMapper, employeeMapper, projectRepository);
        owner = new User();
        owner.setId(1L);
    }

    @Test
    void createSetsOwnerAndProject() {
        PositionDTO dto = new PositionDTO();
        dto.setProjectId(5L);
        Position position = new Position();
        Project project = new Project();
        project.setId(5L);
        project.setUsers(Set.of(owner));

        when(positionMapper.toEntity(dto)).thenReturn(position);
        when(projectRepository.findById(5L)).thenReturn(Optional.of(project));
        when(positionRepository.save(position)).thenReturn(position);
        when(positionMapper.toDto(position)).thenReturn(dto);

        assertSame(dto, service.createPosition(dto, owner));
        assertSame(owner, position.getCreatedBy());
        assertSame(project, position.getProject());
    }

    @Test
    void createRejectsMissingProject() {
        PositionDTO dto = new PositionDTO();
        dto.setProjectId(404L);
        when(positionMapper.toEntity(dto)).thenReturn(new Position());
        when(projectRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class,
                () -> service.createPosition(dto, owner));
    }

    @Test
    void updateScopesLookupByOwner() {
        when(positionRepository.findByIdAndCreatedBy(404L, owner)).thenReturn(Optional.empty());

        assertThrows(RecordNotFoundException.class,
                () -> service.updatePosition(404L, new PositionDTO(), owner));
    }

    @Test
    void deleteAllowsOwnedPosition() {
        Position position = new Position();
        when(positionRepository.findByIdAndCreatedBy(1L, owner)).thenReturn(Optional.of(position));

        service.deletePosition(1L, owner);

        verify(positionRepository).delete(position);
    }
}
