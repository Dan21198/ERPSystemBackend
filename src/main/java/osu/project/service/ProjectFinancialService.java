package osu.project.service;

import osu.project.model.Project;

import java.math.BigDecimal;

public interface ProjectFinancialService {
    BigDecimal calculateTotalAmountSpent(Project project);
    void updateTotalAmountSpent(Project project);
    BigDecimal calculateTotalAmountAllocated(Project project);
    void updateTotalAmountAllocated(Project project);
    void synchronizeContractOrderNames(Project project);
}
