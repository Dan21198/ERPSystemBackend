package osu.project.mapper;

import org.mapstruct.*;
import osu.contract.mapper.ContractMapper;
import osu.employee.mapper.EmployeeMapper;
import osu.project.model.Project;
import osu.project.model.ProjectContractDTO;
import osu.project.model.ProjectDTO;
import osu.position.mapper.PositionMapper;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {PositionMapper.class, EmployeeMapper.class, ContractMapper.class})
public interface ProjectMapper {

    @Mapping(target = "totalAmountSpent", expression = "java(calculateTotalAmountSpent(project))")
    ProjectDTO toDto(Project project);

    @Mapping(target = "users", ignore = true)
    @Mapping(target = "contracts", ignore = true)
    Project toEntity(ProjectDTO projectDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "users", ignore = true)
    @Mapping(target = "contracts", ignore = true)
    void updateProjectFromDto(ProjectDTO projectDTO, @MappingTarget Project project);

    @Mapping(source = "id", target = "projectId")
    @Mapping(source = "contracts", target = "contracts")
    @Mapping(target = "totalAmountSpent", expression = "java(calculateTotalAmountSpent(project))")
    @Mapping(source = "totalAmountAllocated", target = "totalAmountAllocated")
    ProjectContractDTO toProjectContractDto(Project project);

    default java.math.BigDecimal calculateTotalAmountSpent(Project project) {
        if (project == null || project.getPositions() == null || project.getPositions().isEmpty()) {
            return java.math.BigDecimal.ZERO.setScale(2);
        }

        return project.getPositions().stream()
                .filter(java.util.Objects::nonNull)
                .map(osu.position.model.Position::getTotalAmountSpent)
                .filter(java.util.Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
}