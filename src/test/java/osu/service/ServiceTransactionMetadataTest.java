package osu.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionAttribute;
import org.springframework.transaction.interceptor.TransactionAttributeSource;
import osu.assignment.component.AssignmentStatusScheduler;
import osu.assignment.model.AssignmentDTO;
import osu.assignment.service.AssignmentServiceImpl;
import osu.auth.model.LoginUserDto;
import osu.auth.model.RegisterUserDto;
import osu.auth.service.AuthenticationServiceImpl;
import osu.auth.service.JwtService;
import osu.auth.service.TokenBlacklistService;
import osu.contract.model.ContractDTO;
import osu.contract.service.ContractServiceImpl;
import osu.employee.model.Employee;
import osu.employee.model.EmployeeDTO;
import osu.employee.service.EmployeeContractExpirationScheduler;
import osu.employee.service.EmployeeSalaryUpdaterImpl;
import osu.employee.service.EmployeeServiceImpl;
import osu.performanceBonus.model.PerformanceBonus;
import osu.performanceBonus.model.PerformanceBonusDTO;
import osu.performanceBonus.service.PerformanceBonusScheduler;
import osu.performanceBonus.service.PerformanceBonusServiceImpl;
import osu.position.model.Position;
import osu.position.model.PositionDTO;
import osu.position.service.PositionServiceImpl;
import osu.position.service.PositionStatusUpdateServiceScheduler;
import osu.project.enums.ProjectStatus;
import osu.project.model.Project;
import osu.project.model.ProjectDTO;
import osu.project.service.ProjectFinancialServiceImpl;
import osu.project.service.ProjectServiceImpl;
import osu.project.service.ProjectStatusUpdateScheduler;
import osu.tariff.model.TariffDTO;
import osu.tariff.service.TariffServiceImpl;
import osu.user.model.User;
import osu.user.service.UserServiceImpl;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ServiceTransactionMetadataTest {
    private final TransactionAttributeSource transactionAttributeSource =
            new AnnotationTransactionAttributeSource();

    @Test
    void employeeReadsUseReadOnlyRequiredTransactions() throws NoSuchMethodException {
        assertTransaction(EmployeeServiceImpl.class, true,
                method(EmployeeServiceImpl.class, "getEmployee", Long.class, User.class),
                method(EmployeeServiceImpl.class, "getAllEmployees", User.class),
                method(EmployeeServiceImpl.class, "getAllEmployees", User.class, Pageable.class),
                method(EmployeeServiceImpl.class, "findEmployeesByName",
                        String.class, String.class, User.class),
                method(EmployeeServiceImpl.class, "getEmployeesSortedBySalary",
                        String.class, User.class));
    }

    @Test
    void employeeWritesUseWritableRequiredTransactions() throws NoSuchMethodException {
        assertTransaction(EmployeeServiceImpl.class, false,
                method(EmployeeServiceImpl.class, "createEmployee", EmployeeDTO.class, User.class),
                method(EmployeeServiceImpl.class, "updateEmployee",
                        Long.class, EmployeeDTO.class, User.class),
                method(EmployeeServiceImpl.class, "deleteEmployee", Long.class, User.class));
    }

    @Test
    void projectReadsUseReadOnlyRequiredTransactions() throws NoSuchMethodException {
        assertTransaction(ProjectServiceImpl.class, true,
                method(ProjectServiceImpl.class, "getProject", Long.class, User.class),
                method(ProjectServiceImpl.class, "getAllProjects", User.class),
                method(ProjectServiceImpl.class, "getAllEmployeesOnProject", Long.class, User.class),
                method(ProjectServiceImpl.class, "getProjectWithContracts", Long.class, User.class),
                method(ProjectServiceImpl.class, "getProjectsByProjectCode", String.class, User.class),
                method(ProjectServiceImpl.class, "getProjectsByProjectName", String.class, User.class),
                method(ProjectServiceImpl.class, "getProjectsByProjectStatus",
                        ProjectStatus.class, User.class),
                method(ProjectServiceImpl.class, "getAllProjectsOrderedByStartDateAsc", User.class),
                method(ProjectServiceImpl.class, "getAllProjectsOrderedByStartDateDesc", User.class),
                method(ProjectServiceImpl.class, "getAllProjectsOrderedByEndDateAsc", User.class),
                method(ProjectServiceImpl.class, "getAllProjectsOrderedByEndDateDesc", User.class));
    }

    @Test
    void projectWritesUseWritableRequiredTransactions() throws NoSuchMethodException {
        assertTransaction(ProjectServiceImpl.class, false,
                method(ProjectServiceImpl.class, "createProject", ProjectDTO.class, User.class),
                method(ProjectServiceImpl.class, "updateProject", Long.class, ProjectDTO.class, User.class),
                method(ProjectServiceImpl.class, "deleteProject", Long.class, User.class),
                method(ProjectServiceImpl.class, "addPositionToProject", Long.class, Long.class, User.class),
                method(ProjectServiceImpl.class, "removePositionFromProject", Long.class, Long.class, User.class),
                method(ProjectServiceImpl.class, "addContractToProject", Long.class, Long.class, User.class),
                method(ProjectServiceImpl.class, "removeContractFromProject", Long.class, Long.class, User.class));
    }

    @Test
    void assignmentReadsUseReadOnlyAndWritesUseWritableRequiredTransactions()
            throws NoSuchMethodException {
        assertTransaction(AssignmentServiceImpl.class, true,
                method(AssignmentServiceImpl.class, "getAssignmentById", Long.class, User.class),
                method(AssignmentServiceImpl.class, "getAllAssignments", User.class, Pageable.class),
                method(AssignmentServiceImpl.class, "getAllAssignments", User.class));
        assertTransaction(AssignmentServiceImpl.class, false,
                method(AssignmentServiceImpl.class, "createAssignment", AssignmentDTO.class, User.class),
                method(AssignmentServiceImpl.class, "updateAssignment", Long.class,
                AssignmentDTO.class, User.class),
                method(AssignmentServiceImpl.class, "deleteAssignment", Long.class, User.class),
                method(AssignmentServiceImpl.class, "assignTariffAndEmployeeToPosition",
                AssignmentDTO.class, User.class),
                method(AssignmentServiceImpl.class, "deactivateAssignment", Long.class, User.class));
    }

    @Test
    void contractReadsAndWritesHaveAppropriateTransactions() throws NoSuchMethodException {
        assertTransaction(ContractServiceImpl.class, true,
                method(ContractServiceImpl.class, "getContract", Long.class, User.class),
                method(ContractServiceImpl.class, "getAllContracts", User.class));
        assertTransaction(ContractServiceImpl.class, false,
                method(ContractServiceImpl.class, "createContract", ContractDTO.class, User.class),
                method(ContractServiceImpl.class, "updateContract", Long.class, ContractDTO.class, User.class),
                method(ContractServiceImpl.class, "deleteContract", Long.class, User.class));
    }

    @Test
    void tariffReadsAndWritesHaveAppropriateTransactions() throws NoSuchMethodException {
        assertTransaction(TariffServiceImpl.class, true,
                method(TariffServiceImpl.class, "getTariffById", Long.class, User.class),
                method(TariffServiceImpl.class, "getAllTariffs", User.class));
        assertTransaction(TariffServiceImpl.class, false,
                method(TariffServiceImpl.class, "createTariff", TariffDTO.class, User.class),
                method(TariffServiceImpl.class, "updateTariff", Long.class, TariffDTO.class, User.class),
                method(TariffServiceImpl.class, "deleteTariff", Long.class, User.class));
    }

    @Test
    void positionReadsAndWritesHaveAppropriateTransactions() throws NoSuchMethodException {
        assertTransaction(PositionServiceImpl.class, true,
                method(PositionServiceImpl.class, "getPosition", Long.class, User.class),
                method(PositionServiceImpl.class, "getAllPositions", User.class),
                method(PositionServiceImpl.class, "getAllEmployeesOnPosition", Long.class, User.class));
        assertTransaction(PositionServiceImpl.class, false,
                method(PositionServiceImpl.class, "createPosition", PositionDTO.class, User.class),
                method(PositionServiceImpl.class, "updatePosition", Long.class, PositionDTO.class, User.class),
                method(PositionServiceImpl.class, "deletePosition", Long.class, User.class));
    }

    @Test
    void userReadsAndWritesHaveAppropriateTransactions() throws NoSuchMethodException {
        assertTransaction(UserServiceImpl.class, true,
                method(UserServiceImpl.class, "getAllUsers"),
                method(UserServiceImpl.class, "getUserById", Long.class));
        assertTransaction(UserServiceImpl.class, false,
                method(UserServiceImpl.class, "updateUser", Long.class, User.class),
                method(UserServiceImpl.class, "deleteUser", Long.class));
    }

    @Test
    void authenticationAndTokenServicesHaveAppropriateTransactions() throws NoSuchMethodException {
        assertTransaction(AuthenticationServiceImpl.class, false,
                method(AuthenticationServiceImpl.class, "signup", RegisterUserDto.class),
                method(AuthenticationServiceImpl.class, "resetPassword", String.class),
                method(AuthenticationServiceImpl.class, "changePassword",
                        User.class, String.class, String.class));
        assertTransaction(AuthenticationServiceImpl.class, true,
                method(AuthenticationServiceImpl.class, "authenticate", LoginUserDto.class),
                method(AuthenticationServiceImpl.class, "refreshToken", String.class));
        assertTransaction(TokenBlacklistService.class, false,
                method(TokenBlacklistService.class, "blacklistToken", String.class));
        assertTransaction(JwtService.class, true,
                method(JwtService.class, "isRefreshToken", String.class),
                method(JwtService.class, "isTokenBlacklisted", String.class));
    }

    @Test
    void performanceBonusOperationsHaveWritableRequiredTransactions() throws NoSuchMethodException {
        assertTransaction(PerformanceBonusServiceImpl.class, false,
                method(PerformanceBonusServiceImpl.class, "addBonus",
                Long.class, PerformanceBonusDTO.class, User.class),
                method(PerformanceBonusServiceImpl.class, "removeBonus",
                Long.class, Long.class, User.class),
                method(PerformanceBonusServiceImpl.class, "updateBonus",
                Long.class, Long.class, PerformanceBonusDTO.class, User.class),
                method(PerformanceBonusServiceImpl.class, "handleBonusDeactivation", PerformanceBonus.class),
                method(PerformanceBonusServiceImpl.class, "deactivateBonus",
                Long.class, Long.class, User.class),
                method(PerformanceBonusServiceImpl.class, "activateBonus",
                Long.class, Long.class, User.class));
    }

    @Test
    void financialServiceReadsAndWritesHaveAppropriateTransactions() throws NoSuchMethodException {
        assertTransaction(ProjectFinancialServiceImpl.class, true,
                method(ProjectFinancialServiceImpl.class, "calculateTotalAmountSpent", Project.class),
                method(ProjectFinancialServiceImpl.class, "calculateTotalAmountAllocated", Project.class));
        assertTransaction(ProjectFinancialServiceImpl.class, false,
                method(ProjectFinancialServiceImpl.class, "updateTotalAmountSpent", Project.class),
                method(ProjectFinancialServiceImpl.class, "updateTotalAmountAllocated", Project.class),
                method(ProjectFinancialServiceImpl.class, "synchronizeContractOrderNames", Project.class));
        assertTransaction(EmployeeSalaryUpdaterImpl.class, false,
                method(EmployeeSalaryUpdaterImpl.class, "updateEmployeeSalary", Employee.class));
    }

    @Test
    void scheduledDatabaseUpdatesUseWritableRequiredTransactions() throws NoSuchMethodException {
        assertTransaction(AssignmentStatusScheduler.class, false,
                method(AssignmentStatusScheduler.class, "updateAssignmentStatuses"));
        assertTransaction(EmployeeContractExpirationScheduler.class, false,
                method(EmployeeContractExpirationScheduler.class, "checkContractExpirations"));
        assertTransaction(ProjectStatusUpdateScheduler.class, false,
                method(ProjectStatusUpdateScheduler.class, "updateProjectTotalAmountSpent"));
        assertTransaction(PositionStatusUpdateServiceScheduler.class, false,
                method(PositionStatusUpdateServiceScheduler.class, "updatePositionTotalAmountSpent"));
        assertTransaction(PerformanceBonusScheduler.class, false,
                method(PerformanceBonusScheduler.class, "checkPerformanceBonusesValidity"));
    }

    private Method method(Class<?> serviceType, String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        return serviceType.getMethod(name, parameterTypes);
    }

    private void assertTransaction(Class<?> serviceType, boolean readOnly, Method... methods) {
        for (Method method : methods) {
            TransactionAttribute attribute =
                    transactionAttributeSource.getTransactionAttribute(method, serviceType);
            assertNotNull(attribute, () -> method + " must have a transaction");
            assertEquals(readOnly, attribute.isReadOnly(), () -> method + " has wrong read-only setting");
            assertEquals(TransactionDefinition.PROPAGATION_REQUIRED, attribute.getPropagationBehavior(),
                    () -> method + " must use REQUIRED propagation");
        }
    }
}
