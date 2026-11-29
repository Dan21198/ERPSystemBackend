package osu.assignment;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.assignment.mapper.AssignmentMapper;
import osu.assignment.model.Assignment;
import osu.assignment.model.AssignmentDTO;
import osu.assignment.repository.AssignmentRepository;
import osu.assignment.service.AssignmentServiceImpl;
import osu.employee.model.Employee;
import osu.employee.repository.EmployeeRepository;
import osu.exception.BadRequestException;
import osu.exception.ForbiddenException;
import osu.exception.RecordNotFoundException;
import osu.position.service.PositionCalculationService;
import osu.project.service.ProjectFinancialService;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;
import osu.tariff.model.Tariff;
import osu.tariff.repository.TariffRepository;
import osu.employee.service.EmployeeSalaryUpdater;
import osu.user.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceImplTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private AssignmentMapper assignmentMapper;

    @Mock
    private TariffRepository tariffRepository;

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private EmployeeSalaryUpdater salaryUpdater;

    @Mock
    private PositionCalculationService positionCalculationService;

    @Mock
    private ProjectFinancialService projectFinancialService;

    @InjectMocks
    private AssignmentServiceImpl assignmentService;

    private User testUser;
    private Assignment testAssignment;
    private AssignmentDTO testAssignmentDTO;
    private Position testPosition;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);

        testPosition = new Position();
        testPosition.setId(1L);

        testAssignment = new Assignment();
        testAssignment.setId(1L);
        testAssignment.setCreatedBy(testUser);
        testAssignment.setPosition(testPosition);
        testAssignment.setStartDate(LocalDate.now().minusDays(1));
        testAssignment.setEndDate(LocalDate.now().plusDays(1));
        testAssignment.setActive(true);

        testAssignmentDTO = new AssignmentDTO();
        testAssignmentDTO.setId(1L);
        testAssignmentDTO.setStartDate(LocalDate.now().minusDays(1));
        testAssignmentDTO.setEndDate(LocalDate.now().plusDays(1));
        testAssignmentDTO.setAllocatedTimePercentage(100);
        testAssignmentDTO.setEmployeeId(1L);
        testAssignmentDTO.setPositionId(1L);
        testAssignmentDTO.setTariffId(1L);

        Employee testEmployee = new Employee();
        testEmployee.setId(1L);
        testEmployee.setCreatedBy(testUser);
        testPosition.setCreatedBy(testUser);
        Tariff testTariff = new Tariff();
        testTariff.setId(1L);
        testTariff.setCreatedBy(testUser);
        lenient().when(employeeRepository.findByIdAndCreatedBy(1L, testUser)).thenReturn(Optional.of(testEmployee));
        lenient().when(positionRepository.findByIdAndCreatedBy(1L, testUser)).thenReturn(Optional.of(testPosition));
        lenient().when(tariffRepository.findByIdAndCreatedBy(1L, testUser)).thenReturn(Optional.of(testTariff));
    }

    @Nested
    class CreateAssignment {
        @Test
        void shouldCreateNewAssignment() {
            when(assignmentMapper.toEntity(testAssignmentDTO)).thenReturn(testAssignment);
            when(assignmentRepository.save(testAssignment)).thenReturn(testAssignment);
            when(assignmentMapper.toDTO(testAssignment)).thenReturn(testAssignmentDTO);

            AssignmentDTO result = assignmentService.createAssignment(testAssignmentDTO, testUser);

            assertNotNull(result);
            assertEquals(testAssignmentDTO.getId(), result.getId());
            verify(assignmentRepository).save(testAssignment);
        }

        @Test
        void shouldRejectForeignPositionReference() {
            testAssignmentDTO.setPositionId(99L);
            when(positionRepository.findByIdAndCreatedBy(99L, testUser)).thenReturn(Optional.empty());

            assertThrows(ForbiddenException.class,
                    () -> assignmentService.createAssignment(testAssignmentDTO, testUser));
            verify(assignmentRepository, never()).save(any());
        }
    }

    @Nested
    class UpdateAssignment {

        @BeforeEach
        void setUp() {
            User managedUser = mock(User.class);
            when(entityManager.merge(testUser)).thenReturn(managedUser);
        }

        @Test
        void shouldUpdateExistingAssignment() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));
            when(assignmentRepository.save(testAssignment)).thenReturn(testAssignment);
            when(assignmentMapper.toDTO(testAssignment)).thenReturn(testAssignmentDTO);

            AssignmentDTO result = assignmentService.updateAssignment(1L, testAssignmentDTO, testUser);

            assertNotNull(result);
            verify(assignmentRepository).save(testAssignment);
        }

        @Test
        void shouldThrowWhenAssignmentNotFound() {
            when(assignmentRepository.findById(999L)).thenReturn(Optional.empty());

            RecordNotFoundException exception = assertThrows(RecordNotFoundException.class,
                    () -> assignmentService.updateAssignment(999L, testAssignmentDTO, testUser));

            assertEquals("Assignment not found", exception.getReason());
        }

        @Test
        void shouldThrowWhenUserNotAuthorized() {
            User otherUser = new User();
            otherUser.setId(2L);
            testAssignment.setCreatedBy(otherUser);

            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));
            when(entityManager.merge(testUser)).thenReturn(testUser);

            assertThrows(ForbiddenException.class,
                    () -> assignmentService.updateAssignment(1L, testAssignmentDTO, testUser));
        }

        @Nested
        class DateValidation {
            private Assignment testAssignment;
            private AssignmentDTO testAssignmentDTO;

            @BeforeEach
            void setUp(){
                testAssignment = new Assignment();
                testAssignment.setId(1L);
                testAssignment.setCreatedBy(testUser);
                testAssignment.setActive(true);
                testAssignment.setStartDate(LocalDate.now().minusDays(1));
                testAssignment.setEndDate(LocalDate.now().plusDays(1));

                testAssignmentDTO = new AssignmentDTO();
                testAssignmentDTO.setId(1L);
                testAssignmentDTO.setStartDate(testAssignment.getStartDate());
                testAssignmentDTO.setEndDate(testAssignment.getEndDate());
                testAssignmentDTO.setEmployeeId(1L);
                testAssignmentDTO.setPositionId(1L);
                testAssignmentDTO.setTariffId(1L);

                // Mock mapper to update entity dates from DTO
                doAnswer(inv -> {
                    AssignmentDTO dto = inv.getArgument(0);
                    Assignment entity = inv.getArgument(1);
                    entity.setStartDate(dto.getStartDate());
                    entity.setEndDate(dto.getEndDate());
                    return null;
                }).when(assignmentMapper).updateEntityFromDTO(any(), any());

                when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));
                when(entityManager.merge(testUser)).thenReturn(testUser);
                lenient().when(assignmentMapper.toDTO(any())).thenReturn(testAssignmentDTO);
                lenient().when(assignmentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            }

            @Test
            void shouldSetActiveWhenDatesAreCurrent() {
                assignmentService.updateAssignment(1L, testAssignmentDTO, testUser);
                assertTrue(testAssignment.isActive());
            }

            @Test
            void shouldSetInactiveWhenDatesInPast() {
                testAssignmentDTO.setStartDate(LocalDate.now().minusDays(2));
                testAssignmentDTO.setEndDate(LocalDate.now().minusDays(1));

                assignmentService.updateAssignment(1L, testAssignmentDTO, testUser);
                assertFalse(testAssignment.isActive());
            }

            @Test
            void shouldSetInactiveWhenDatesInFuture() {
                testAssignmentDTO.setStartDate(LocalDate.now().plusDays(1));
                testAssignmentDTO.setEndDate(LocalDate.now().plusDays(2));

                assignmentService.updateAssignment(1L, testAssignmentDTO, testUser);
                assertFalse(testAssignment.isActive());
            }

            @Test
            void shouldRejectWhenDatesNull() {
                testAssignmentDTO.setStartDate(null);
                testAssignmentDTO.setEndDate(null);

                assertThrows(BadRequestException.class,
                        () -> assignmentService.updateAssignment(1L, testAssignmentDTO, testUser));
            }

            @Test
            void shouldRejectWhenStartDateNull() {
                testAssignmentDTO.setStartDate(null);
                testAssignmentDTO.setEndDate(LocalDate.now().plusDays(1));

                assertThrows(BadRequestException.class,
                        () -> assignmentService.updateAssignment(1L, testAssignmentDTO, testUser));
            }

            @Test
            void shouldRejectWhenEndDateNull() {
                testAssignmentDTO.setStartDate(LocalDate.now().minusDays(1));
                testAssignmentDTO.setEndDate(null);

                assertThrows(BadRequestException.class,
                        () -> assignmentService.updateAssignment(1L, testAssignmentDTO, testUser));
            }
        }
    }

    @Nested
    class DeleteAssignment {
        @Test
        void shouldDeleteExistingAssignment() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));

            assignmentService.deleteAssignment(1L, testUser);

            verify(assignmentRepository).delete(testAssignment);
        }

        @Test
        void shouldThrowWhenAssignmentNotFound() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(RecordNotFoundException.class,
                    () -> assignmentService.deleteAssignment(1L, testUser));
        }

        @Test
        void shouldThrowWhenUserNotAuthorized() {
            User otherUser = new User();
            otherUser.setId(2L);
            testAssignment.setCreatedBy(otherUser);
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));

            assertThrows(ForbiddenException.class,
                    () -> assignmentService.deleteAssignment(1L, testUser));
        }
    }

    @Nested
    class GetAssignmentById {
        @Test
        void shouldReturnAssignmentWhenExists() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));
            when(assignmentMapper.toDTO(testAssignment)).thenReturn(testAssignmentDTO);

            AssignmentDTO result = assignmentService.getAssignmentById(1L, testUser);

            assertNotNull(result);
            assertEquals(testAssignmentDTO.getId(), result.getId());
        }

        @Test
        void shouldThrowWhenAssignmentNotFound() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(RecordNotFoundException.class,
                    () -> assignmentService.getAssignmentById(1L, testUser));
        }

        @Test
        void shouldThrowWhenUserNotAuthorized() {
            User otherUser = new User();
            otherUser.setId(2L);
            testAssignment.setCreatedBy(otherUser);
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));

            assertThrows(ForbiddenException.class,
                    () -> assignmentService.getAssignmentById(1L, testUser));
        }
    }

    @Nested
    class GetAllAssignments {
        @Test
        void shouldReturnUserAssignments() {
            when(entityManager.merge(testUser)).thenReturn(testUser);
            Hibernate.initialize(testUser.getProjects());
            when(assignmentRepository.findByCreatedBy(testUser)).thenReturn(List.of(testAssignment));
            when(assignmentMapper.toDTO(testAssignment)).thenReturn(testAssignmentDTO);

            List<AssignmentDTO> result = assignmentService.getAllAssignments(testUser);

            assertEquals(1, result.size());
            assertEquals(testAssignmentDTO.getId(), result.getFirst().getId());
        }
    }

    @Nested
    class AssignTariffAndEmployee {
        @Test
        void shouldAssignTariffAndEmployee() {
            when(assignmentMapper.toEntity(
                    testAssignmentDTO,
                    employeeRepository,
                    positionRepository,
                    tariffRepository
            )).thenReturn(testAssignment);
            when(assignmentRepository.save(testAssignment)).thenReturn(testAssignment);
            when(positionRepository.save(testPosition)).thenReturn(testPosition);
            when(assignmentMapper.toDTO(testAssignment)).thenReturn(testAssignmentDTO);

            AssignmentDTO result = assignmentService.assignTariffAndEmployeeToPosition(testAssignmentDTO, testUser);

            assertNotNull(result);
            verify(positionRepository).save(testPosition);
        }
    }

    @Nested
    class DeactivateAssignment {
        @BeforeEach
        void setUp() {
            when(entityManager.merge(testUser)).thenReturn(testUser);
        }

        @Test
        void shouldDeactivateAssignment() {
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));
            when(assignmentRepository.save(testAssignment)).thenReturn(testAssignment);
            when(positionRepository.save(testPosition)).thenReturn(testPosition);
            when(assignmentMapper.toDTO(testAssignment)).thenReturn(testAssignmentDTO);

            AssignmentDTO result = assignmentService.deactivateAssignment(1L, testUser);

            assertNotNull(result);
            assertFalse(testAssignment.isActive());
            assertEquals(LocalDate.now(), testAssignment.getEndDate());
        }

        @Test
        void shouldThrowWhenAssignmentNotFound() {
            when(assignmentRepository.findById(999L)).thenReturn(Optional.empty());

            RecordNotFoundException exception = assertThrows(RecordNotFoundException.class,
                    () -> assignmentService.deactivateAssignment(999L, testUser));

            assertEquals("Assignment not found", exception.getReason());
        }

        @Test
        void shouldThrowWhenUserNotAuthorized() {
            User otherUser = new User();
            otherUser.setId(2L);
            testAssignment.setCreatedBy(otherUser);
            when(assignmentRepository.findById(1L)).thenReturn(Optional.of(testAssignment));

            assertThrows(ForbiddenException.class,
                    () -> assignmentService.deactivateAssignment(1L, testUser));
        }
    }
}