package osu.position.service;

import org.springframework.stereotype.Service;
import osu.assignment.model.Assignment;
import osu.performanceBonus.model.PerformanceBonus;
import osu.position.model.Position;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class PositionCalculationServiceImpl implements PositionCalculationService {

    @Override
    public Long calculateDurationInMonths(Position position) {
        if (position.getStartDate() != null && position.getEndDate() != null) {
            return ChronoUnit.MONTHS.between(position.getStartDate(), position.getEndDate());
        }
        return null;
    }

    @Override
    public BigDecimal calculateFte(Position position) {
        Long durationInMonths = calculateDurationInMonths(position);
        if (position.getAllocatedTimePercentage() != null && durationInMonths != null) {
            return BigDecimal.valueOf(durationInMonths)
                    .multiply(BigDecimal.valueOf(position.getAllocatedTimePercentage()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return null;
    }

    @Override
    public void updateTotalAmountSpent(Position position) {
        if (position.getAssignments() == null || position.getAssignments().isEmpty()) {
            position.setTotalAmountSpent(BigDecimal.ZERO.setScale(2));
            return;
        }

        BigDecimal totalAmount = position.getAssignments().stream()
                .filter(a -> a.getTariff() != null)
                .map(this::calculateAssignmentCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        position.setTotalAmountSpent(totalAmount);
    }

    @Override
    public void checkAllowedSpentAmount(Position position) {
        if (position.getAllowedSpentAmount() == null) return;
        BigDecimal totalSpent = position.getTotalAmountSpent() == null
                ? BigDecimal.ZERO.setScale(2)
                : position.getTotalAmountSpent();
        boolean isOver = totalSpent.compareTo(position.getAllowedSpentAmount()) > 0;
        position.setIsOverAllowedSpentAmount(isOver);
    }

    @Override
    public BigDecimal calculateAssignmentCost(Assignment assignment) {
        if (!isValidAssignment(assignment)) {
            return BigDecimal.ZERO.setScale(2);
        }

        LocalDate startDate = assignment.getStartDate();
        LocalDate endDate = determineEndDate(assignment);

        if (isStartAfterEnd(startDate, endDate)) {
            return BigDecimal.ZERO.setScale(2);
        }

        return calculateBaseCost(assignment, startDate, endDate)
                .add(calculateBonusCost(assignment))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isValidAssignment(Assignment assignment) {
        return assignment.getTariff() != null
                && assignment.getAllocatedTimePercentage() != null
                && assignment.getStartDate() != null;
    }

    private boolean isStartAfterEnd(LocalDate startDate, LocalDate endDate) {
        return startDate.isAfter(endDate);
    }

    private LocalDate determineEndDate(Assignment assignment) {
        return Optional.ofNullable(assignment.getEndDate())
                .filter(endDate -> endDate.isBefore(LocalDate.now()))
                .orElse(LocalDate.now());
    }

    private BigDecimal calculateBaseCost(Assignment assignment, LocalDate startDate, LocalDate endDate) {
        BigDecimal monthlyCost = calculateMonthlyCost(assignment);
        BigDecimal totalCost = BigDecimal.ZERO;
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            YearMonth yearMonth = YearMonth.from(currentDate);
            LocalDate periodEnd = calculatePeriodEnd(yearMonth, endDate);

            totalCost = totalCost.add(calculatePeriodCost(monthlyCost, yearMonth, currentDate, periodEnd));
            currentDate = periodEnd.plusDays(1);
        }

        return totalCost.setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate calculatePeriodEnd(YearMonth yearMonth, LocalDate endDate) {
        LocalDate monthEnd = yearMonth.atEndOfMonth();
        return endDate.isBefore(monthEnd) ? endDate : monthEnd;
    }

    private BigDecimal calculatePeriodCost(BigDecimal monthlyCost, YearMonth yearMonth,
                                           LocalDate periodStart, LocalDate periodEnd) {
        int daysInMonth = yearMonth.lengthOfMonth();
        long daysInPeriod = ChronoUnit.DAYS.between(periodStart, periodEnd) + 1;
        BigDecimal dailyRate = monthlyCost.divide(BigDecimal.valueOf(daysInMonth), 10, RoundingMode.HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(daysInPeriod)).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateMonthlyCost(Assignment assignment) {
        BigDecimal wageTariff = assignment.getTariff().getWageTariff();
        if (wageTariff == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        return wageTariff.multiply(BigDecimal.valueOf(assignment.getAllocatedTimePercentage()))
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateBonusCost(Assignment assignment) {
        if (assignment.getPerformanceBonuses() == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        return assignment.getPerformanceBonuses().stream()
                .filter(this::isEligibleBonus)
                .map(PerformanceBonus::getAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isEligibleBonus(PerformanceBonus bonus) {
        LocalDate eligibilityDate = bonus.getPerformanceBonusEligibilityDate();

        if (eligibilityDate == null) {
            return true;
        }

        YearMonth currentMonth = YearMonth.from(LocalDate.now());
        YearMonth bonusMonth = YearMonth.from(eligibilityDate);

        return bonusMonth.isBefore(currentMonth) || bonusMonth.equals(currentMonth);
    }
}