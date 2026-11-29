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
        first.setTotalAmountSpent(100.0);
        Position second = new Position();
        second.setTotalAmountSpent(250.0);
        Project project = new Project();
        project.setPositions(Set.of(first, second));

        assertEquals(350.0, service.calculateTotalAmountSpent(project), 0.000001);
    }

    @Test
    void totalsAllocatedAcrossAllContracts() {
        Contract first = new Contract();
        first.setAvailableAmount(400.0);
        Contract second = new Contract();
        second.setAvailableAmount(125.0);
        Project project = new Project();
        project.setContracts(Set.of(first, second));

        assertEquals(525.0, service.calculateTotalAmountAllocated(project), 0.000001);
    }

    @Test
    void nullProjectAndEmptyCollectionsReturnZero() {
        assertEquals(0.0, service.calculateTotalAmountSpent(null), 0.000001);

        Project project = new Project();
        assertEquals(0.0, service.calculateTotalAmountAllocated(project), 0.000001);
    }
}
