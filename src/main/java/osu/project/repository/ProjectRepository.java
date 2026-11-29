package osu.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import osu.project.enums.ProjectStatus;
import osu.project.model.Project;
import osu.user.model.User;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByProjectCodeIgnoreCase(String projectCode);

    List<Project> findByProjectNameIgnoreCaseContaining(String projectName);

    List<Project> findByProjectStatus(ProjectStatus projectStatus);

    List<Project> findAllByOrderByProjectStartAsc();

    List<Project> findAllByOrderByProjectStartDesc();

    List<Project> findAllByOrderByProjectEndAsc();

    List<Project> findAllByOrderByProjectEndDesc();

    List<Project> findByUsersContaining(User user);

    List<Project> findByUsersContainingAndProjectCodeIgnoreCase(User user, String projectCode);

    List<Project> findByUsersContainingAndProjectNameIgnoreCaseContaining(User user, String projectName);

    List<Project> findByUsersContainingAndProjectStatus(User user, ProjectStatus projectStatus);

    List<Project> findByUsersContainingOrderByProjectStartAsc(User user);

    List<Project> findByUsersContainingOrderByProjectStartDesc(User user);

    List<Project> findByUsersContainingOrderByProjectEndAsc(User user);

    List<Project> findByUsersContainingOrderByProjectEndDesc(User user);

}