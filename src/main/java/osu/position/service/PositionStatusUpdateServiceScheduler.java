package osu.position.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import osu.position.model.Position;
import osu.position.repository.PositionRepository;

import java.util.List;

@Service
public class PositionStatusUpdateServiceScheduler {

    private final PositionRepository positionRepository;
    private final PositionCalculationService calculationService;

    @Autowired
    public PositionStatusUpdateServiceScheduler(PositionRepository positionRepository, PositionCalculationService calculationService) {
        this.positionRepository = positionRepository;
        this.calculationService = calculationService;
    }


    @Scheduled(cron = "0 0 0 * * ?") // Runs every day at midnight
    @Transactional
    public void updatePositionTotalAmountSpent() {
        List<Position> positions = positionRepository.findAll();

        for (Position position : positions) {
            calculationService.updateTotalAmountSpent(position);
            calculationService.checkAllowedSpentAmount(position);
            positionRepository.save(position);
        }
    }
}
