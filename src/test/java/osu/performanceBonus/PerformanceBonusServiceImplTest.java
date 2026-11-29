package osu.performanceBonus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.assignment.model.Assignment;
import osu.assignment.repository.AssignmentRepository;
import osu.employee.service.EmployeeSalaryUpdater;
import osu.performanceBonus.mapper.PerformanceBonusMapper;
import osu.performanceBonus.model.PerformanceBonus;
import osu.performanceBonus.model.PerformanceBonusDTO;
import osu.performanceBonus.repository.PerformanceBonusRepository;
import osu.performanceBonus.service.PerformanceBonusServiceImpl;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;
import osu.exception.BadRequestException;
import osu.exception.ConflictException;
import osu.position.service.PositionCalculationService;
import osu.user.model.User;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerformanceBonusServiceImplTest {
    @Mock AssignmentRepository assignmentRepository;
    @Mock PerformanceBonusRepository bonusRepository;
    @Mock PerformanceBonusMapper mapper;
    @Mock EmployeeSalaryUpdater salaryUpdater;
    @Mock PositionRepository positionRepository;
    @Mock PositionCalculationService positionCalculationService;

    private PerformanceBonusServiceImpl service;
    private User owner;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        service = new PerformanceBonusServiceImpl(assignmentRepository, bonusRepository, mapper,
                salaryUpdater, positionRepository, positionCalculationService);
        owner = new User();
        owner.setId(1L);
        assignment = new Assignment();
        assignment.setId(10L);
        assignment.setCreatedBy(owner);
        assignment.setEmployee(new osu.employee.model.Employee());
        assignment.setPosition(new Position());
    }

    @Test
    void addBonusWritesOwnerAndRecalculatesEmployeeAndPosition() {
        PerformanceBonusDTO dto = new PerformanceBonusDTO();
        PerformanceBonus bonus = new PerformanceBonus();
        when(assignmentRepository.findById(10L)).thenReturn(Optional.of(assignment));
        when(mapper.toEntity(dto)).thenReturn(bonus);
        when(bonusRepository.save(bonus)).thenReturn(bonus);
        when(mapper.toDto(bonus)).thenReturn(dto);

        assertSame(dto, service.addBonus(10L, dto, owner));

        assertSame(assignment, bonus.getAssignment());
        assertSame(owner, bonus.getCreatedBy());
        verify(salaryUpdater).updateEmployeeSalary(assignment.getEmployee());
        verify(positionCalculationService).updateTotalAmountSpent(assignment.getPosition());
        verify(positionRepository).save(assignment.getPosition());
    }

    @Test
    void activateRejectsPastEligibilityDate() {
        PerformanceBonus bonus = new PerformanceBonus();
        bonus.setId(20L);
        bonus.setAssignment(assignment);
        bonus.setPerformanceBonusEligibilityDate(LocalDate.now().minusDays(1));

        when(assignmentRepository.findById(10L)).thenReturn(Optional.of(assignment));
        when(bonusRepository.findById(20L)).thenReturn(Optional.of(bonus));

        assertThrows(BadRequestException.class,
                () -> service.activateBonus(10L, 20L, owner));
        verify(bonusRepository, never()).save(any());
    }

    @Test
    void deactivateBonusIsPersistedAndRecalculates() {
        PerformanceBonus bonus = new PerformanceBonus();
        bonus.setId(20L);
        bonus.setAssignment(assignment);
        bonus.setIsActive(true);

        when(assignmentRepository.findById(10L)).thenReturn(Optional.of(assignment));
        when(bonusRepository.findById(20L)).thenReturn(Optional.of(bonus));
        when(bonusRepository.save(bonus)).thenReturn(bonus);
        when(mapper.toDto(bonus)).thenReturn(new PerformanceBonusDTO());

        service.deactivateBonus(10L, 20L, owner);

        assertFalse(bonus.getIsActive());
        verify(salaryUpdater).updateEmployeeSalary(assignment.getEmployee());
    }

    @Test
    void rejectsBonusBelongingToAnotherAssignment() {
        Assignment other = new Assignment();
        other.setId(99L);
        PerformanceBonus bonus = new PerformanceBonus();
        bonus.setId(20L);
        bonus.setAssignment(other);

        when(assignmentRepository.findById(10L)).thenReturn(Optional.of(assignment));
        when(bonusRepository.findById(20L)).thenReturn(Optional.of(bonus));

        assertThrows(ConflictException.class,
                () -> service.removeBonus(10L, 20L, owner));
    }
}
