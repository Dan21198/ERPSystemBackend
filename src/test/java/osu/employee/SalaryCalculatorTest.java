package osu.employee;

import org.junit.jupiter.api.Test;
import osu.assignment.model.Assignment;
import osu.employee.service.SalaryCalculator;
import osu.performanceBonus.model.PerformanceBonus;
import osu.tariff.model.Tariff;

import java.util.HashSet;
import java.util.Set;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SalaryCalculatorTest {
    private final SalaryCalculator calculator = new SalaryCalculator();

    @Test
    void calculatesActiveTariffAndBonusAmounts() {
        Tariff tariff = new Tariff();
        tariff.setWageTariff(new BigDecimal("5000.00"));

        Assignment assignment = new Assignment();
        assignment.setActive(true);
        assignment.setAllocatedTimePercentage(50);
        assignment.setTariff(tariff);

        PerformanceBonus bonus = new PerformanceBonus();
        bonus.setIsActive(true);
        bonus.setAmount(new BigDecimal("300.00"));
        assignment.setPerformanceBonuses(Set.of(bonus));

        assertEquals(new BigDecimal("2800.00"), calculator.calculateGrossSalary(Set.of(assignment)));
    }

    @Test
    void roundsMonetaryResultsWithHalfUp() {
        Tariff tariff = new Tariff();
        tariff.setWageTariff(new BigDecimal("100.05"));

        Assignment assignment = new Assignment();
        assignment.setActive(true);
        assignment.setAllocatedTimePercentage(33);
        assignment.setTariff(tariff);

        PerformanceBonus bonus = new PerformanceBonus();
        bonus.setIsActive(true);
        bonus.setAmount(new BigDecimal("0.005"));
        assignment.setPerformanceBonuses(Set.of(bonus));

        assertEquals(new BigDecimal("33.03"),
                calculator.calculateGrossSalary(Set.of(assignment)));
    }

    @Test
    void ignoresInactiveAssignmentsAndInactiveBonuses() {
        Tariff tariff = new Tariff();
        tariff.setWageTariff(new BigDecimal("5000.00"));

        Assignment inactive = new Assignment();
        inactive.setActive(false);
        inactive.setAllocatedTimePercentage(100);
        inactive.setTariff(tariff);
        inactive.setPerformanceBonuses(new HashSet<>());

        PerformanceBonus inactiveBonus = new PerformanceBonus();
        inactiveBonus.setIsActive(false);
        inactiveBonus.setAmount(new BigDecimal("1000.00"));

        Assignment active = new Assignment();
        active.setActive(true);
        active.setAllocatedTimePercentage(100);
        active.setTariff(tariff);
        active.setPerformanceBonuses(Set.of(inactiveBonus));

        assertEquals(new BigDecimal("5000.00"), calculator.calculateGrossSalary(Set.of(inactive, active)));
    }
}
