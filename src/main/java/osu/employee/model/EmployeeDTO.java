package osu.employee.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import osu.assignment.model.AssignmentDTO;
import osu.user.model.UserDto;
import java.util.Date;
import java.util.Set;
import java.math.BigDecimal;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class EmployeeDTO {

    private Long id;

    private String userDefinedId;

    @NotBlank(message = "First name cannot be blank")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name cannot be blank")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    private String lastName;

    @Size(max = 100, message = "Title before name must not exceed 100 characters")
    private String titleBeforeName;

    @Size(max = 100, message = "Title after name must not exceed 100 characters")
    private String titleAfterName;

    @NotNull(message = "Contract start date is required")
    private Date contractStart;

    private Date contractEnd;

    @NotNull(message = "Workload percentage is required")
    @DecimalMin(value = "0", message = "Workload percentage must be at least 0")
    @DecimalMax(value = "100", message = "Workload percentage must not exceed 100")
    private Double workloadPercentage;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private int wageClass;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal tariffAmount;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal grossSalary;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean contractAboutToExpire;

    @Valid
    private Set<AssignmentDTO> assignments;
    private UserDto createdBy;
}
