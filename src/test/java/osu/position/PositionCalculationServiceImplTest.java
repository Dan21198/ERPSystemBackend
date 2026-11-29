package osu.position;

import org.junit.jupiter.api.Test;
import osu.assignment.model.Assignment;
import osu.position.model.Position;
import osu.position.service.PositionCalculationServiceImpl;

import java.time.LocalDate;
import java.util.Set;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PositionCalculationServiceImplTest {
    private final PositionCalculationServiceImpl service = new PositionCalculationServiceImpl();

    @Test
    void calculatesDurationAndFte() {
        Position position = new Position();
        position.setStartDate(LocalDate.of(2026, 1, 1));
        position.setEndDate(LocalDate.of(2026, 7, 1));
        position.setAllocatedTimePercentage(80);

        assertEquals(6L, service.calculateDurationInMonths(position));
        assertEquals(new BigDecimal("4.80"), service.calculateFte(position));
    }

    @Test
    void returnsNoFinancialCalculationsForIncompletePosition() {
        Position position = new Position();
        position.setAllocatedTimePercentage(50);

        assertNull(service.calculateDurationInMonths(position));
        assertNull(service.calculateFte(position));
    }

    @Test
    void updateTotalSpentHandlesEmptyAssignments() {
        Position position = new Position();
        position.setAssignments(Set.of());

        service.updateTotalAmountSpent(position);

        assertEquals(BigDecimal.ZERO.setScale(2), position.getTotalAmountSpent());
    }

    @Test
    void allowedSpentAmountFlagIsBasedOnCalculatedTotal() {
        Position position = new Position();
        position.setTotalAmountSpent(new BigDecimal("150.00"));
        position.setAllowedSpentAmount(new BigDecimal("100.00"));

        service.checkAllowedSpentAmount(position);

        assertTrue(position.getIsOverAllowedSpentAmount());
    }

    @Test
    void assignmentCostIsZeroForMissingTariff() {
        Assignment assignment = new Assignment();
        assignment.setStartDate(LocalDate.now());

        assertEquals(BigDecimal.ZERO.setScale(2), service.calculateAssignmentCost(assignment));
    }
}
