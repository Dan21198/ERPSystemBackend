package osu.employee;

import org.junit.jupiter.api.Test;
import osu.assignment.model.Assignment;
import osu.employee.service.SalaryCalculator;
import osu.performanceBonus.model.PerformanceBonus;
import osu.tariff.model.Tariff;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SalaryCalculatorTest {
    private final SalaryCalculator calculator = new SalaryCalculator();

    @Test
    void calculatesActiveTariffAndBonusAmounts() {
        Tariff tariff = new Tariff();
        tariff.setWageTariff(5000.0);

        Assignment assignment = new Assignment();
        assignment.setActive(true);
        assignment.setAllocatedTimePercentage(50);
        assignment.setTariff(tariff);

        PerformanceBonus bonus = new PerformanceBonus();
        bonus.setIsActive(true);
        bonus.setAmount(300.0);
        assignment.setPerformanceBonuses(Set.of(bonus));

        assertEquals(2800.0, calculator.calculateGrossSalary(Set.of(assignment)), 0.000001);
    }

    @Test
    void ignoresInactiveAssignmentsAndInactiveBonuses() {
        Tariff tariff = new Tariff();
        tariff.setWageTariff(5000.0);

        Assignment inactive = new Assignment();
        inactive.setActive(false);
        inactive.setAllocatedTimePercentage(100);
        inactive.setTariff(tariff);
        inactive.setPerformanceBonuses(new HashSet<>());

        PerformanceBonus inactiveBonus = new PerformanceBonus();
        inactiveBonus.setIsActive(false);
        inactiveBonus.setAmount(1000.0);

        Assignment active = new Assignment();
        active.setActive(true);
        active.setAllocatedTimePercentage(100);
        active.setTariff(tariff);
        active.setPerformanceBonuses(Set.of(inactiveBonus));

        assertEquals(5000.0, calculator.calculateGrossSalary(Set.of(inactive, active)), 0.000001);
    }
}
