package osu.tariff;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.exception.ForbiddenException;
import osu.exception.RecordNotFoundException;
import osu.tariff.mapper.TariffMapper;
import osu.tariff.model.Tariff;
import osu.tariff.model.TariffDTO;
import osu.tariff.repository.TariffRepository;
import osu.tariff.service.TariffServiceImpl;
import osu.user.model.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TariffServiceImplTest {
    @Mock TariffRepository repository;
    @Mock TariffMapper mapper;
    private TariffServiceImpl service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new TariffServiceImpl(repository, mapper);
        owner = new User();
        owner.setId(1L);
    }

    @Test
    void createSetsAuthenticatedOwner() {
        TariffDTO dto = new TariffDTO();
        Tariff tariff = new Tariff();
        when(mapper.toEntity(dto)).thenReturn(tariff);
        when(repository.save(tariff)).thenReturn(tariff);
        when(mapper.toDto(tariff)).thenReturn(dto);

        assertSame(dto, service.createTariff(dto, owner));
        assertSame(owner, tariff.getCreatedBy());
    }

    @Test
    void updateRejectsDifferentOwner() {
        Tariff tariff = new Tariff();
        tariff.setCreatedBy(new User());
        tariff.getCreatedBy().setId(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(tariff));

        assertThrows(ForbiddenException.class,
                () -> service.updateTariff(1L, new TariffDTO(), owner));
    }

    @Test
    void deleteAllowsOwner() {
        Tariff tariff = new Tariff();
        tariff.setCreatedBy(owner);
        when(repository.findById(1L)).thenReturn(Optional.of(tariff));

        service.deleteTariff(1L, owner);

        verify(repository).deleteById(1L);
    }

    @Test
    void getRejectsUnknownTariff() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(RecordNotFoundException.class,
                () -> service.getTariffById(404L, owner));
    }
}
