package osu.contract.service;

import osu.contract.mapper.ContractMapper;
import osu.contract.model.Contract;
import osu.contract.model.ContractDTO;
import osu.contract.repository.ContractRepository;
import osu.exception.RecordNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import osu.project.model.Project;
import osu.project.repository.ProjectRepository;
import osu.project.service.ProjectFinancialService;
import osu.exception.ForbiddenException;
import osu.user.model.User;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;
    private final ContractMapper contractMapper;
    private final ProjectRepository projectRepository;
    private final ProjectFinancialService projectFinancialService;

    @Autowired
    public ContractServiceImpl(ContractRepository contractRepository, ContractMapper contractMapper,
                               ProjectRepository projectRepository,
                               ProjectFinancialService projectFinancialService) {
        this.contractRepository = contractRepository;
        this.contractMapper = contractMapper;
        this.projectRepository = projectRepository;
        this.projectFinancialService = projectFinancialService;
    }

    public ContractServiceImpl(ContractRepository contractRepository, ContractMapper contractMapper,
                               ProjectRepository projectRepository) {
        this(contractRepository, contractMapper, projectRepository, null);
    }


    @Override
    @Transactional
    public ContractDTO createContract(ContractDTO contractDTO, User authenticatedUser) {
        Contract contract = contractMapper.toEntity(contractDTO);
        if (contractDTO.getProjectId() != null) {
            Project project = projectRepository.findById(contractDTO.getProjectId())
                    .orElseThrow(() -> new RecordNotFoundException("Project not found"));
            if (project.getUsers() == null || !project.getUsers().contains(authenticatedUser)) {
                throw new ForbiddenException("Project is not accessible to the authenticated user");
            }
            contract.setProject(project);
        }
        contract.setCreatedBy(authenticatedUser);
        Contract savedContract = contractRepository.save(contract);
        recalculateProject(savedContract.getProject());
        return contractMapper.toDto(savedContract);
    }

    @Override
    @Transactional(readOnly = true)
    public ContractDTO getContract(Long id, User authenticatedUser) {
        Contract contract = contractRepository.findByIdAndCreatedBy(id, authenticatedUser)
                .orElseThrow(() -> new RecordNotFoundException("Contract not found or unauthorized"));
        return contractMapper.toDto(contract);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContractDTO> getAllContracts(User authenticatedUser) {
        return contractRepository.findByCreatedBy(authenticatedUser).stream()
                .map(contractMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ContractDTO updateContract(Long id, ContractDTO contractDTO, User authenticatedUser) {
        Contract existingContract = contractRepository.findByIdAndCreatedBy(id, authenticatedUser)
                .orElseThrow(() -> new RecordNotFoundException("Contract not found or unauthorized"));
        Project oldProject = existingContract.getProject();

        contractMapper.toEntity(contractDTO, existingContract);

        if (contractDTO.getProjectId() != null) {
            Project project = projectRepository.findById(contractDTO.getProjectId())
                    .orElseThrow(() -> new RecordNotFoundException("Project not found"));
            if (project.getUsers() == null || !project.getUsers().contains(authenticatedUser)) {
                throw new ForbiddenException("Project is not accessible to the authenticated user");
            }
            existingContract.setProject(project);
        } else {
            existingContract.setProject(null);
        }

        Contract updatedContract = contractRepository.save(existingContract);
        recalculateProject(oldProject);
        recalculateProject(updatedContract.getProject());
        return contractMapper.toDto(updatedContract);
    }

    @Override
    @Transactional
    public void deleteContract(Long id, User authenticatedUser) {
        Contract contract = contractRepository.findByIdAndCreatedBy(id, authenticatedUser)
                .orElseThrow(() -> new RecordNotFoundException("Contract not found or unauthorized"));
        Project project = contract.getProject();
        contractRepository.delete(contract);
        recalculateProject(project);
    }

    private void recalculateProject(Project project) {
        if (project == null || projectFinancialService == null) {
            return;
        }
        projectFinancialService.updateTotalAmountAllocated(project);
        projectRepository.save(project);
    }
}