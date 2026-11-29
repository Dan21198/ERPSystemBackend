package osu.assignment;

import org.junit.jupiter.api.Test;
import osu.assignment.model.Assignment;
import osu.assignment.service.AssignmentDatePolicy;
import osu.exception.BadRequestException;
import osu.exception.BadRequestException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentDatePolicyTest {
    @Test
    void rejectsMissingDatesAndReversedRange() {
        assertThrows(BadRequestException.class,
                () -> AssignmentDatePolicy.validate(null, LocalDate.now()));
        assertTrue(AssignmentDatePolicy.isActive(LocalDate.now().minusDays(1), null));
        assertThrows(BadRequestException.class,
                () -> AssignmentDatePolicy.validate(LocalDate.now().plusDays(1), LocalDate.now()));
    }

    @Test
    void includesBothStartAndEndDates() {
        LocalDate today = LocalDate.now();
        assertTrue(AssignmentDatePolicy.isActive(today, today));
        assertTrue(AssignmentDatePolicy.isActive(today.minusDays(1), today));
        assertFalse(AssignmentDatePolicy.isActive(today.plusDays(1), today.plusDays(2)));
    }

    @Test
    void updatesAssignmentStatus() {
        Assignment assignment = new Assignment();
        assignment.setStartDate(LocalDate.now().minusDays(1));
        assignment.setEndDate(LocalDate.now());

        AssignmentDatePolicy.updateActiveStatus(assignment);

        assertTrue(assignment.isActive());
    }
}
