package osu.tariff.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import osu.tariff.model.Tariff;
import osu.tariff.model.TariffDTO;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TariffMapper {
    TariffDTO toDto(Tariff tariff);

    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Tariff toEntity(TariffDTO tariffDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "assignments", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    void updateTariffFromDto(TariffDTO tariffDTO, @MappingTarget Tariff existingTariff);
}
