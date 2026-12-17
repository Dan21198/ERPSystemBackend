package osu.position.mapper;

import org.mapstruct.*;
import osu.position.model.Position;
import osu.position.model.PositionDTO;
import osu.position.service.PositionCalculationService;
import osu.config.SpringContext;

import java.math.BigDecimal;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PositionMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "totalAmountSpent", source = "totalAmountSpent")
    @Mapping(target = "durationInMonths", ignore = true)
    @Mapping(target = "fte", ignore = true)
    PositionDTO toDto(Position position, @Context PositionCalculationService calculationService);

    @Mapping(target = "isOverAllowedSpentAmount", source = "isOverAllowedSpentAmount")
    default PositionDTO toDto(Position position) {
        return toDto(position, SpringContext.getBean(PositionCalculationService.class));
    }

    @Mapping(target = "project", ignore = true)
    @Mapping(target = "totalAmountSpent", ignore = true)
    @Mapping(target = "isOverAllowedSpentAmount", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Position toEntity(PositionDTO positionDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "totalAmountSpent", ignore = true)
    @Mapping(target = "isOverAllowedSpentAmount", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateEntityFromDto(PositionDTO positionDTO, @MappingTarget Position position);

    @AfterMapping
    default void mapComputedFields(Position position,
                                   @MappingTarget PositionDTO dto,
                                   @Context PositionCalculationService calculationService) {
        if (position == null) return;
        if (position.getStartDate() != null && position.getEndDate() != null) {
            dto.setDurationInMonths(calculationService.calculateDurationInMonths(position));
            dto.setFte(calculationService.calculateFte(position));
        }
        dto.setTotalAmountSpent(position.getTotalAmountSpent() != null
                ? position.getTotalAmountSpent()
                : BigDecimal.ZERO.setScale(2));
        dto.setAllowedSpentAmount(position.getAllowedSpentAmount());
        dto.setIsOverAllowedSpentAmount(position.getIsOverAllowedSpentAmount() != null
                ? position.getIsOverAllowedSpentAmount()
                : false);
    }
}