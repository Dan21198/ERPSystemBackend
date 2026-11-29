package osu.position.service;

import osu.assignment.model.Assignment;
import osu.position.model.Position;

import java.math.BigDecimal;

public interface PositionCalculationService {
    Long calculateDurationInMonths(Position position);
    BigDecimal calculateFte(Position position);
    void updateTotalAmountSpent(Position position);
    BigDecimal calculateAssignmentCost(Assignment assignment);
    void checkAllowedSpentAmount(Position position);
}
