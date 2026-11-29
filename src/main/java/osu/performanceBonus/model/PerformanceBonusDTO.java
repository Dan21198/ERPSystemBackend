package osu.performanceBonus.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.math.BigDecimal;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class PerformanceBonusDTO {
    private Long id;

    private Long assignmentId;

    @NotNull(message = "Amount must not be null")
    @PositiveOrZero(message = "Amount must be zero or positive")
    private BigDecimal amount;

    @FutureOrPresent(message = "End date must be in the future or present")
    private LocalDate performanceBonusEligibilityDate;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Boolean isActive;
}
