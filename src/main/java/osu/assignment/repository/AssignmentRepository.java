package osu.assignment.repository;

import osu.assignment.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import osu.employee.model.Employee;
import osu.user.model.User;

import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    void deleteByEmployee(Employee existingEmployee);

    List<Assignment> findByCreatedBy(User authenticatedUser);

    Page<Assignment> findByCreatedBy(User authenticatedUser, Pageable pageable);

    Set<Assignment> findByEmployee(Employee employee);
}