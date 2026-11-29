package osu.performanceBonus.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import osu.assignment.model.Assignment;
import osu.user.model.User;

import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class PerformanceBonus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Amount must not be null")
    @PositiveOrZero(message = "Amount must be zero or positive")
    @Column(precision = 19, scale = 2)
    private BigDecimal amount;

    @FutureOrPresent(message = "End date must be in the future or present")
    private LocalDate performanceBonusEligibilityDate;

    @NotNull(message = "Active state must not be null")
    private Boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id")
    @ToString.Exclude
    private Assignment assignment;

    @PrePersist
    public void prePersist() {
        if (isActive == null) {
            isActive = true;
        }
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    @JsonManagedReference
    @ToString.Exclude
    private User createdBy;

    public boolean shouldBeDeactivated() {
        return performanceBonusEligibilityDate != null &&
                LocalDate.now().isAfter(performanceBonusEligibilityDate) &&
                isActive;
    }
}