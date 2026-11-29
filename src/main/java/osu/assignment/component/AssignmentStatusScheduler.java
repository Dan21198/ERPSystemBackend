package osu.assignment.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import osu.assignment.repository.AssignmentRepository;
import osu.assignment.service.AssignmentDatePolicy;

@Component
public class AssignmentStatusScheduler {

    private final AssignmentRepository assignmentRepository;

    @Autowired
    public AssignmentStatusScheduler(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    // Run every day at midnight
    @Scheduled(cron = "0 0 0 * * ?")
    public void updateAssignmentStatuses() {
        assignmentRepository.findAll().forEach(assignment -> {
            AssignmentDatePolicy.updateActiveStatus(assignment);
            assignmentRepository.save(assignment);
        });
    }
}