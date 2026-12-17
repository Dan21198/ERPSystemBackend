package osu.project.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import osu.contract.model.Contract;
import osu.position.model.Position;
import osu.project.model.Project;
import org.springframework.stereotype.Service;
import org.hibernate.Hibernate;

import java.util.Objects;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ProjectFinancialServiceImpl implements ProjectFinancialService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalAmountSpent(Project project) {
        if (project == null) {
            return BigDecimal.ZERO.setScale(2);
        }

        if (project.getId() != null) {
            Project managedProject = entityManager.find(Project.class, project.getId());
            if (managedProject != null) {
                Hibernate.initialize(managedProject.getPositions());
                project = managedProject;
            }
        }

        if (project.getPositions() == null || project.getPositions().isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }

        return project.getPositions().stream()
                .filter(Objects::nonNull)
                .map(Position::getTotalAmountSpent)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional
    public void updateTotalAmountSpent(Project project) {
        if (project != null) {
            BigDecimal totalAmount = calculateTotalAmountSpent(project);
            project.setTotalAmountSpent(totalAmount);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateTotalAmountAllocated(Project project) {
        if (project == null) {
            return BigDecimal.ZERO.setScale(2);
        }

        if (project.getId() != null) {
            Project managedProject = entityManager.find(Project.class, project.getId());
            if (managedProject != null) {
                Hibernate.initialize(managedProject.getContracts());
                project = managedProject;
            }
        }

        if (project.getContracts() == null || project.getContracts().isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }

        return project.getContracts().stream()
                .filter(Objects::nonNull)
                .map(Contract::getAvailableAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    @Transactional
    public void updateTotalAmountAllocated(Project project) {
        if (project != null) {
            BigDecimal totalAmount = calculateTotalAmountAllocated(project);
            project.setTotalAmountAllocated(totalAmount);
        }
    }

    @Override
    @Transactional
    public void synchronizeContractOrderNames(Project project) {
        if (project != null && project.getContracts() != null) {
            project.getContracts().forEach(Contract::synchronizeOrderName);
        }
    }
}