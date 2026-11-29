package osu.employee.service;

import osu.assignment.model.Assignment;
import osu.performanceBonus.model.PerformanceBonus;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class SalaryCalculator {

    public BigDecimal calculateGrossSalary(Collection<Assignment> assignments) {
        BigDecimal tariffAmount = calculateCurrentTariffAmount(assignments);
        BigDecimal activeBonuses = calculateActivePerformanceBonuses(assignments);
        return tariffAmount.add(activeBonuses).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCurrentTariffAmount(Collection<Assignment> assignments) {
        return assignments.stream()
                .filter(Assignment::isActive)
                .filter(assignment -> assignment.getTariff() != null)
                .filter(assignment -> assignment.getTariff().getWageTariff() != null)
                .filter(assignment -> assignment.getAllocatedTimePercentage() != null)
                .map(assignment -> assignment.getTariff().getWageTariff()
                        .multiply(BigDecimal.valueOf(assignment.getAllocatedTimePercentage())
                                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateActivePerformanceBonuses(Collection<Assignment> assignments) {
        return assignments.stream()
                .filter(Assignment::isActive)
                .flatMap(assignment -> assignment.getPerformanceBonuses() == null
                        ? java.util.stream.Stream.empty()
                        : assignment.getPerformanceBonuses().stream())
                .filter(PerformanceBonus::getIsActive)
                .map(PerformanceBonus::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

}