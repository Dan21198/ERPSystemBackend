package osu.assignment.service;

import osu.assignment.model.AssignmentDTO;
import osu.user.model.User;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AssignmentService {
    AssignmentDTO createAssignment(AssignmentDTO assignmentDTO, User authenticatedUser);
    AssignmentDTO updateAssignment(Long id, AssignmentDTO assignmentDTO, User authenticatedUser);
    void deleteAssignment(Long id, User authenticatedUser);
    AssignmentDTO getAssignmentById(Long id, User authenticatedUser);
    List<AssignmentDTO> getAllAssignments(User authenticatedUser);

    Page<AssignmentDTO> getAllAssignments(User authenticatedUser, Pageable pageable);
    AssignmentDTO assignTariffAndEmployeeToPosition(AssignmentDTO assignmentDTO, User authenticatedUser);
    AssignmentDTO deactivateAssignment(Long id, User authenticatedUser);
}