package osu.assignment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.assignment.mapper.AssignmentMapperImpl;
import osu.assignment.mapper.PositionMapperHelper;
import osu.assignment.mapper.TariffMapperHelper;
import osu.assignment.model.*;
import osu.employee.model.Employee;
import osu.employee.repository.EmployeeRepository;
import osu.exception.RecordNotFoundException;
import osu.performanceBonus.model.PerformanceBonus;
import osu.performanceBonus.model.PerformanceBonusDTO;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;
import osu.tariff.model.Tariff;
import osu.tariff.repository.TariffRepository;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AssignmentMapperTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private TariffRepository tariffRepository;

    @Mock
    private PositionMapperHelper positionMapperHelper;

    @Mock
    private TariffMapperHelper tariffMapperHelper;

    @InjectMocks
    private AssignmentMapperImpl assignmentMapper;

    private Employee employee;
    private Position position;
    private Tariff tariff;
    private Assignment assignment;
    private AssignmentDTO assignmentDTO;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);

        position = new Position();
        position.setId(2L);

        tariff = new Tariff();
        tariff.setId(3L);

        PerformanceBonus performanceBonus = new PerformanceBonus();
        performanceBonus.setId(1L);

        PerformanceBonusDTO performanceBonusDTO = new PerformanceBonusDTO();
        performanceBonusDTO.setId(1L);

        assignment = new Assignment();
        assignment.setId(1L);
        assignment.setEmployee(employee);
        assignment.setPosition(position);
        assignment.setTariff(tariff);
        assignment.setStartDate(LocalDate.of(2023, 1, 1));
        assignment.setEndDate(LocalDate.of(2023, 12, 31));
        assignment.setAllocatedTimePercentage(80);
        assignment.setActive(true);

        Set<PerformanceBonus> bonuses = new HashSet<>();
        bonuses.add(performanceBonus);
        assignment.setPerformanceBonuses(bonuses);

        assignmentDTO = new AssignmentDTO();
        assignmentDTO.setId(1L);
        assignmentDTO.setEmployeeId(1L);
        assignmentDTO.setPositionId(2L);
        assignmentDTO.setTariffId(3L);
        assignmentDTO.setStartDate(LocalDate.of(2023, 1, 1));
        assignmentDTO.setEndDate(LocalDate.of(2023, 12, 31));
        assignmentDTO.setAllocatedTimePercentage(80);
        assignmentDTO.setActive(true);

        Set<PerformanceBonusDTO> bonusesDTO = new HashSet<>();
        bonusesDTO.add(performanceBonusDTO);
        assignmentDTO.setPerformanceBonuses(bonusesDTO);
    }

    @Test
    void testToEntity() {
        when(positionMapperHelper.mapPosition(2L)).thenReturn(position);
        when(tariffMapperHelper.mapTariff(3L)).thenReturn(tariff);

        Assignment result = assignmentMapper.toEntity(assignmentDTO);

        assertNotNull(result);
        assertEquals(1L, result.getEmployee().getId());
        assertEquals(position, result.getPosition());
        assertEquals(tariff, result.getTariff());
        assertEquals(LocalDate.of(2023, 1, 1), result.getStartDate());
        assertEquals(LocalDate.of(2023, 12, 31), result.getEndDate());
        assertEquals(80, result.getAllocatedTimePercentage());
        assertTrue(result.isActive());
        assertNotNull(result.getPerformanceBonuses());
        assertTrue(result.getPerformanceBonuses().isEmpty());
    }

    @Test
    void testToEntityWithRepositories() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(positionRepository.findById(2L)).thenReturn(Optional.of(position));
        when(tariffRepository.findById(3L)).thenReturn(Optional.of(tariff));

        Assignment result = assignmentMapper.toEntity(assignmentDTO, employeeRepository, positionRepository, tariffRepository);

        assertNotNull(result);
        assertEquals(employee, result.getEmployee());
        assertEquals(position, result.getPosition());
        assertEquals(tariff, result.getTariff());

        verify(employeeRepository).findById(1L);
        verify(positionRepository).findById(2L);
        verify(tariffRepository).findById(3L);
    }

    @Test
    void testToDTO() {
        AssignmentDTO result = assignmentMapper.toDTO(assignment);

        assertNotNull(result);
        assertEquals(1L, result.getEmployeeId());
        assertEquals(2L, result.getPositionId());
        assertEquals(3L, result.getTariffId());
        assertEquals(LocalDate.of(2023, 1, 1), result.getStartDate());
        assertEquals(LocalDate.of(2023, 12, 31), result.getEndDate());
        assertEquals(80, result.getAllocatedTimePercentage());
        assertTrue(result.isActive());
        assertNotNull(result.getPerformanceBonuses());

        result.getPerformanceBonuses().forEach(bonus ->
                assertEquals(1L, bonus.getAssignmentId()));
    }

    @Test
    void testUpdateEntityFromDTO() {
        when(positionMapperHelper.mapPosition(2L)).thenReturn(position);
        when(tariffMapperHelper.mapTariff(3L)).thenReturn(tariff);

        Assignment entityToUpdate = new Assignment();

        entityToUpdate.setId(1L);
        entityToUpdate.setStartDate(LocalDate.of(2022, 1, 1));
        entityToUpdate.setEndDate(LocalDate.of(2022, 12, 31));

        AssignmentDTO updatedDTO = new AssignmentDTO();
        updatedDTO.setStartDate(LocalDate.of(2023, 1, 1));
        updatedDTO.setEndDate(LocalDate.of(2023, 12, 31));
        updatedDTO.setEmployeeId(1L);
        updatedDTO.setPositionId(2L);
        updatedDTO.setTariffId(3L);

        assignmentMapper.updateEntityFromDTO(updatedDTO, entityToUpdate);

        assertEquals(LocalDate.of(2023, 1, 1), entityToUpdate.getStartDate());
        assertEquals(LocalDate.of(2023, 12, 31), entityToUpdate.getEndDate());
        assertEquals(1L, entityToUpdate.getEmployee().getId());
        assertEquals(position, entityToUpdate.getPosition());
        assertEquals(tariff, entityToUpdate.getTariff());
    }

    @Test
    void testAfterToEntity() {
        Assignment emptyEntity = new Assignment();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(positionRepository.findById(2L)).thenReturn(Optional.of(position));
        when(tariffRepository.findById(3L)).thenReturn(Optional.of(tariff));

        assignmentMapper.afterToEntity(assignmentDTO, emptyEntity, employeeRepository, positionRepository, tariffRepository);

        assertEquals(employee, emptyEntity.getEmployee());
        assertEquals(position, emptyEntity.getPosition());
        assertEquals(tariff, emptyEntity.getTariff());
    }

    @Test
    void testAfterToEntityWithMissingEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        Assignment emptyEntity = new Assignment();
        RecordNotFoundException exception = assertThrows(RecordNotFoundException.class, () ->
                assignmentMapper.afterToEntity(assignmentDTO, emptyEntity, employeeRepository,
                        positionRepository, tariffRepository));

        assertTrue(exception.getReason().contains("Employee not found"));
    }

    @Test
    void testAfterMapping() {
        AssignmentDTO dto = new AssignmentDTO();
        Set<PerformanceBonusDTO> bonuses = new HashSet<>();
        PerformanceBonusDTO bonus = new PerformanceBonusDTO();
        bonuses.add(bonus);
        dto.setPerformanceBonuses(bonuses);

        Assignment entity = new Assignment();
        entity.setId(1L);

        assignmentMapper.afterMapping(dto, entity);

        assertEquals(1L, dto.getPerformanceBonuses().iterator().next().getAssignmentId());
    }
}
