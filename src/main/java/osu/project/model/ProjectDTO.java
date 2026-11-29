package osu.project.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import osu.position.model.PositionDTO;
import osu.user.model.UserDto;
import java.util.Date;
import java.util.Set;
import java.math.BigDecimal;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class ProjectDTO {
    private Long id;

    @NotBlank(message = "Project code cannot be blank")
    @Size(max = 50, message = "Project code must not exceed 50 characters")
    private String projectCode;

    @NotBlank(message = "Project name cannot be blank")
    @Size(max = 100, message = "Project name must not exceed 100 characters")
    private String projectName;

    private String projectStatus;

    private Date projectStart;

    private Date projectEnd;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal totalAmountSpent;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal totalAmountAllocated;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Set<PositionDTO> positions;

    private Set<UserDto> users;
}