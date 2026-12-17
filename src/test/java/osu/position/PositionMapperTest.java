package osu.position;

import org.junit.jupiter.api.Test;
import osu.position.mapper.PositionMapperImpl;
import osu.position.model.Position;
import osu.position.model.PositionDTO;
import osu.position.service.PositionCalculationServiceImpl;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PositionMapperTest {
    private final PositionMapperImpl mapper = new PositionMapperImpl();

    @Test
    void mapsAllowedSpentAmountWhenCreatingPosition() {
        PositionDTO dto = new PositionDTO();
        dto.setAllowedSpentAmount(new BigDecimal("1250.00"));

        Position position = mapper.toEntity(dto);

        assertEquals(new BigDecimal("1250.00"), position.getAllowedSpentAmount());
    }

    @Test
    void mapsAllowedSpentAmountWhenUpdatingPosition() {
        Position position = new Position();
        position.setAllowedSpentAmount(new BigDecimal("500.00"));

        PositionDTO dto = new PositionDTO();
        dto.setAllowedSpentAmount(new BigDecimal("1250.00"));

        mapper.updateEntityFromDto(dto, position);

        assertEquals(new BigDecimal("1250.00"), position.getAllowedSpentAmount());
    }

    @Test
    void mapsMissingTotalAmountSpentAsTwoDecimalZero() {
        Position position = new Position();
        position.setTotalAmountSpent(null);

        PositionDTO dto = mapper.toDto(position, new PositionCalculationServiceImpl());

        assertEquals(new BigDecimal("0.00"), dto.getTotalAmountSpent());
    }
}
