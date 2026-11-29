package osu.position;

import org.junit.jupiter.api.Test;
import osu.assignment.model.Assignment;
import osu.position.model.Position;
import osu.position.service.PositionCalculationServiceImpl;
import osu.tariff.model.Tariff;

import java.time.LocalDate;
import java.util.Set;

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
        assertEquals(4.8, service.calculateFte(position), 0.000001);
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

        assertEquals(0.0, position.getTotalAmountSpent(), 0.000001);
    }

    @Test
    void allowedSpentAmountFlagIsBasedOnCalculatedTotal() {
        Position position = new Position();
        position.setTotalAmountSpent(150.0);
        position.setAllowedSpentAmount(100.0);

        service.checkAllowedSpentAmount(position);

        assertTrue(position.getIsOverAllowedSpentAmount());
    }

    @Test
    void assignmentCostIsZeroForMissingTariff() {
        Assignment assignment = new Assignment();
        assignment.setStartDate(LocalDate.now());

        assertEquals(0.0, service.calculateAssignmentCost(assignment), 0.000001);
    }
}
