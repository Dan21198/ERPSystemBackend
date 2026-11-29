package osu.project;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import osu.contract.model.Contract;
import osu.position.model.Position;
import osu.project.model.Project;
import osu.project.service.ProjectFinancialServiceImpl;

import java.util.Set;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class ProjectFinancialServiceImplTest {
    @Mock EntityManager entityManager;
    private ProjectFinancialServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ProjectFinancialServiceImpl();
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
    }

    @Test
    void totalsSpentAcrossAllPositions() {
        Position first = new Position();
        first.setTotalAmountSpent(new BigDecimal("100.00"));
        Position second = new Position();
        second.setTotalAmountSpent(new BigDecimal("250.00"));
        Project project = new Project();
        project.setPositions(Set.of(first, second));

        assertEquals(new BigDecimal("350.00"), service.calculateTotalAmountSpent(project));
    }

    @Test
    void totalsAllocatedAcrossAllContracts() {
        Contract first = new Contract();
        first.setAvailableAmount(new BigDecimal("400.00"));
        Contract second = new Contract();
        second.setAvailableAmount(new BigDecimal("125.00"));
        Project project = new Project();
        project.setContracts(Set.of(first, second));

        assertEquals(new BigDecimal("525.00"), service.calculateTotalAmountAllocated(project));
    }

    @Test
    void nullProjectAndEmptyCollectionsReturnZero() {
        assertEquals(BigDecimal.ZERO.setScale(2), service.calculateTotalAmountSpent(null));

        Project project = new Project();
        assertEquals(BigDecimal.ZERO.setScale(2), service.calculateTotalAmountAllocated(project));
    }
}
