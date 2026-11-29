package osu.assignment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import osu.assignment.controller.AssignmentController;
import osu.assignment.model.AssignmentDTO;
import osu.assignment.service.AssignmentService;
import osu.user.model.User;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentControllerTest {

    @Mock
    private AssignmentService assignmentService;

    @InjectMocks
    private AssignmentController assignmentController;

    @Mock
    private User authenticatedUser;

    private AssignmentDTO testAssignmentDTO;

    @BeforeEach
    void setUp() {
        testAssignmentDTO = new AssignmentDTO();
        testAssignmentDTO.setId(1L);
        testAssignmentDTO.setEmployeeId(1L);
        testAssignmentDTO.setPositionId(1L);
        testAssignmentDTO.setTariffId(1L);
        testAssignmentDTO.setStartDate(LocalDate.now());
        testAssignmentDTO.setEndDate(LocalDate.now().plusMonths(6));
        testAssignmentDTO.setAllocatedTimePercentage(100);
        testAssignmentDTO.setActive(true);
    }


    @Test
    void createAssignment_ShouldReturnCreatedAssignment() {
        when(assignmentService.createAssignment(any(AssignmentDTO.class), any(User.class)))
                .thenReturn(testAssignmentDTO);

        ResponseEntity<AssignmentDTO> response = assignmentController.createAssignment(testAssignmentDTO, authenticatedUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(testAssignmentDTO, response.getBody());
        verify(assignmentService).createAssignment(testAssignmentDTO, authenticatedUser);
    }

    @Test
    void updateAssignment_ShouldReturnUpdatedAssignment() {
        Long id = 1L;
        when(assignmentService.updateAssignment(eq(id), any(AssignmentDTO.class), any(User.class)))
                .thenReturn(testAssignmentDTO);

        ResponseEntity<AssignmentDTO> response = assignmentController.updateAssignment(id, testAssignmentDTO, authenticatedUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testAssignmentDTO, response.getBody());
        verify(assignmentService).updateAssignment(id, testAssignmentDTO, authenticatedUser);
    }

    @Test
    void deleteAssignment_ShouldReturnNoContent() {
        Long id = 1L;
        doNothing().when(assignmentService).deleteAssignment(id, authenticatedUser);

        ResponseEntity<Void> response = assignmentController.deleteAssignment(id, authenticatedUser);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(assignmentService).deleteAssignment(id, authenticatedUser);
    }

    @Test
    void getAssignmentById_ShouldReturnAssignment() {
        Long id = 1L;
        when(assignmentService.getAssignmentById(id, authenticatedUser)).thenReturn(testAssignmentDTO);

        ResponseEntity<AssignmentDTO> response = assignmentController.getAssignmentById(id, authenticatedUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testAssignmentDTO, response.getBody());
        verify(assignmentService).getAssignmentById(id, authenticatedUser);
    }

    @Test
    void getAllAssignments_ShouldReturnAllAssignments() {
        List<AssignmentDTO> assignmentList = Arrays.asList(testAssignmentDTO, new AssignmentDTO());
        Page<AssignmentDTO> page = new PageImpl<>(assignmentList);
        when(assignmentService.getAllAssignments(authenticatedUser, Pageable.unpaged()))
                .thenReturn(page);

        ResponseEntity<Page<AssignmentDTO>> response =
                assignmentController.getAllAssignments(authenticatedUser, Pageable.unpaged());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(assignmentList, response.getBody().getContent());
        assertEquals(2, response.getBody().getContent().size());
        verify(assignmentService).getAllAssignments(authenticatedUser, Pageable.unpaged());
    }

    @Test
    void assignTariffAndEmployeeToPosition_ShouldReturnAssignment() {
        when(assignmentService.assignTariffAndEmployeeToPosition(any(AssignmentDTO.class), any(User.class)))
                .thenReturn(testAssignmentDTO);

        ResponseEntity<AssignmentDTO> response = assignmentController.assignTariffAndEmployeeToPosition(testAssignmentDTO, authenticatedUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(testAssignmentDTO, response.getBody());
        verify(assignmentService).assignTariffAndEmployeeToPosition(testAssignmentDTO, authenticatedUser);
    }

    @Test
    void deactivateAssignment_ShouldReturnDeactivatedAssignment() {
        Long id = 1L;
        AssignmentDTO deactivatedAssignment = new AssignmentDTO();
        deactivatedAssignment.setId(id);
        deactivatedAssignment.setActive(false);

        when(assignmentService.deactivateAssignment(id, authenticatedUser)).thenReturn(deactivatedAssignment);

        ResponseEntity<AssignmentDTO> response = assignmentController.deactivateAssignment(id, authenticatedUser);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(deactivatedAssignment, response.getBody());
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isActive());
        verify(assignmentService).deactivateAssignment(id, authenticatedUser);
    }
}
