package osu.project.model;

import lombok.ToString;
import lombok.Value;
import osu.contract.model.ContractDTO;
import osu.project.enums.ProjectStatus;

import java.util.Date;
import java.util.Set;
import java.math.BigDecimal;

@Value
@ToString
public class ProjectContractDTO {

    Long projectId;
    String projectCode;
    String projectName;
    ProjectStatus projectStatus;
    Date projectStart;
    Date projectEnd;
    BigDecimal totalAmountSpent;
    BigDecimal totalAmountAllocated;
    Set<ContractDTO> contracts;
}