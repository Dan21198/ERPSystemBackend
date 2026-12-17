package osu.tariff.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import osu.tariff.mapper.TariffMapper;
import osu.tariff.model.Tariff;
import osu.tariff.model.TariffDTO;
import osu.tariff.repository.TariffRepository;
import osu.exception.ForbiddenException;
import osu.exception.RecordNotFoundException;
import osu.user.model.User;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TariffServiceImpl implements TariffService {

    private final TariffRepository tariffRepository;
    private final TariffMapper tariffMapper;

    @Override
    @Transactional
    public TariffDTO createTariff(TariffDTO tariffDTO, User authenticatedUser) {
        Tariff tariff = tariffMapper.toEntity(tariffDTO);
        tariff.setCreatedBy(authenticatedUser);
        Tariff savedTariff = tariffRepository.save(tariff);
        return tariffMapper.toDto(savedTariff);
    }

    @Override
    @Transactional
    public TariffDTO updateTariff(Long id, TariffDTO tariffDTO, User authenticatedUser) {
        Tariff existingTariff = tariffRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Tariff not found"));

        if (!existingTariff.getCreatedBy().equals(authenticatedUser)) {
            throw new ForbiddenException("Unauthorized to update this tariff");
        }

        tariffMapper.updateTariffFromDto(tariffDTO, existingTariff);
        Tariff updatedTariff = tariffRepository.save(existingTariff);
        return tariffMapper.toDto(updatedTariff);
    }

    @Override
    @Transactional
    public void deleteTariff(Long id, User authenticatedUser) {
        Tariff tariff = tariffRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Tariff not found"));

        if (!tariff.getCreatedBy().equals(authenticatedUser)) {
            throw new ForbiddenException("Unauthorized to delete this tariff");
        }

        tariffRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public TariffDTO getTariffById(Long id, User authenticatedUser) {
        Tariff tariff = tariffRepository.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Tariff not found"));

         if (!tariff.getCreatedBy().equals(authenticatedUser)) {
             throw new ForbiddenException("Unauthorized to view this tariff");
         }

        return tariffMapper.toDto(tariff);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TariffDTO> getAllTariffs(User authenticatedUser) {
        List<Tariff> tariffs = tariffRepository.findByCreatedBy(authenticatedUser);

        return tariffs.stream()
                .map(tariffMapper::toDto)
                .collect(Collectors.toList());
    }
}