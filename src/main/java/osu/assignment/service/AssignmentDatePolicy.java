package osu.assignment.service;

import osu.exception.BadRequestException;

import osu.assignment.model.Assignment;

import java.time.LocalDate;

public final class AssignmentDatePolicy {
    private AssignmentDatePolicy() {
    }

    public static void validate(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new BadRequestException("Assignment start date is required");
        }
        if (endDate != null && startDate.isAfter(endDate)) {
            throw new BadRequestException("Assignment start date must not be after end date");
        }
    }

    public static boolean isActive(LocalDate startDate, LocalDate endDate) {
        validate(startDate, endDate);
        LocalDate today = LocalDate.now();
        return !today.isBefore(startDate) && (endDate == null || !today.isAfter(endDate));
    }

    public static void updateActiveStatus(Assignment assignment) {
        assignment.setActive(isActive(assignment.getStartDate(), assignment.getEndDate()));
    }
}
