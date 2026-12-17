package osu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import osu.assignment.model.Assignment;
import osu.assignment.model.AssignmentDTO;
import osu.assignment.repository.AssignmentRepository;
import osu.employee.model.EmployeeDTO;
import osu.employee.model.Employee;
import osu.employee.repository.EmployeeRepository;
import osu.employee.service.EmployeeService;
import osu.exception.BadRequestException;
import osu.user.model.User;
import osu.user.repository.UserRepository;

import java.time.LocalDate;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:rollback-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "security.jwt.secret-key=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
        "security.jwt.expiration-time=3600000",
        "security.jwt.refresh-expiration-time=86400000",
        "spring.mail.host=localhost",
        "spring.mail.port=2525",
        "spring.mail.username=test",
        "spring.mail.password=test"
})
class CrossResourceRollbackIntegrationTest {

    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private UserRepository userRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private AssignmentRepository assignmentRepository;
    @Autowired private EmployeeService employeeService;

    @Test
    void employeeAndAssignmentRollBackTogetherWhenSecondWriteFails() {
        long employeesBefore = employeeRepository.count();
        long assignmentsBefore = assignmentRepository.count();
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        assertThrows(RuntimeException.class, () -> transaction.execute(new TransactionCallbackWithoutResult() {
            @Override
            protected void doInTransactionWithoutResult(TransactionStatus status) {
                User user = new User();
                user.setEmail("rollback@example.com");
                user.setPassword("hash");
                user.setRole("USER");
                user.setIsActive(true);
                user = userRepository.save(user);

                Employee employee = new Employee();
                employee.setFirstName("Rollback");
                employee.setLastName("Test");
                employee.setContractStart(new Date());
                employee.setWorkloadPercentage(100.0);
                employee.setCreatedBy(user);
                employee = employeeRepository.save(employee);

                Assignment assignment = new Assignment();
                assignment.setEmployee(employee);
                assignment.setCreatedBy(user);
                assignment.setActive(false);
                assignmentRepository.save(assignment);

                throw new RuntimeException("Simulated cross-resource write failure");
            }
        }));

        assertEquals(employeesBefore, employeeRepository.count());
        assertEquals(assignmentsBefore, assignmentRepository.count());
    }

    @Test
    void employeeServiceRollsBackEmployeeWhenNestedAssignmentIsInvalid() {
        User user = new User();
        user.setEmail("service-rollback@example.com");
        user.setPassword("hash");
        user.setRole("USER");
        user.setIsActive(true);
        User authenticatedUser = userRepository.save(user);

        long employeesBefore = employeeRepository.count();
        long assignmentsBefore = assignmentRepository.count();
        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setFirstName("Service");
        employeeDTO.setLastName("Rollback");
        employeeDTO.setContractStart(new Date());
        employeeDTO.setWorkloadPercentage(100.0);

        AssignmentDTO assignmentDTO = new AssignmentDTO();
        assignmentDTO.setStartDate(LocalDate.now().plusDays(1));
        assignmentDTO.setEndDate(LocalDate.now());
        employeeDTO.setAssignments(Set.of(assignmentDTO));

        assertThrows(BadRequestException.class,
                () -> employeeService.createEmployee(employeeDTO, authenticatedUser));

        assertEquals(employeesBefore, employeeRepository.count());
        assertEquals(assignmentsBefore, assignmentRepository.count());
    }

    @Test
    void employeeNameSearchScopesFirstAndLastNameMatchesToTheOwner() {
        User owner = saveUser("search-owner@example.com");
        User otherUser = saveUser("search-other@example.com");

        saveEmployee(owner, "MatchFirst", "Owner");
        saveEmployee(owner, "Owner", "MatchLast");
        saveEmployee(otherUser, "Other", "MatchLast");

        assertEquals(Set.of("MatchFirst", "Owner"),
                employeeRepository.searchByNameForCreator(owner, "Match", "Match")
                        .stream()
                        .map(Employee::getFirstName)
                        .collect(Collectors.toSet()));
    }

    private User saveUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setPassword("hash");
        user.setRole("USER");
        user.setIsActive(true);
        return userRepository.save(user);
    }

    private Employee saveEmployee(User owner, String firstName, String lastName) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setContractStart(new Date());
        employee.setWorkloadPercentage(100.0);
        employee.setCreatedBy(owner);
        return employeeRepository.save(employee);
    }
}
