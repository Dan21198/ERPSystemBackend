package osu.employee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import osu.employee.model.Employee;
import osu.user.model.User;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByCreatedBy(User authenticatedUser);

    Page<Employee> findByCreatedBy(User authenticatedUser, Pageable pageable);

    Optional<Employee> findByIdAndCreatedBy(Long id, User authenticatedUser);

    @Query("""
            SELECT e FROM Employee e
            WHERE e.createdBy = :authenticatedUser
              AND ((:firstName IS NOT NULL AND e.firstName LIKE CONCAT('%', :firstName, '%'))
                OR (:lastName IS NOT NULL AND e.lastName LIKE CONCAT('%', :lastName, '%')))
            """)
    List<Employee> searchByNameForCreator(
            @Param("authenticatedUser") User authenticatedUser,
            @Param("firstName") String firstName,
            @Param("lastName") String lastName);

    List<Employee> findByCreatedByOrderByGrossSalaryDesc(User authenticatedUser);

    List<Employee> findByCreatedByOrderByGrossSalaryAsc(User authenticatedUser);
}