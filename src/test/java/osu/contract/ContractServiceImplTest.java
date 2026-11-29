package osu.contract;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.contract.mapper.ContractMapper;
import osu.contract.model.Contract;
import osu.contract.model.ContractDTO;
import osu.contract.repository.ContractRepository;
import osu.contract.service.ContractServiceImpl;
import osu.exception.RecordNotFoundException;
import osu.project.repository.ProjectRepository;
import osu.user.model.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContractServiceImplTest {
    @Mock ContractRepository repository;
    @Mock ContractMapper mapper;
    @Mock ProjectRepository projectRepository;
    private ContractServiceImpl service;
    private User owner;

    @BeforeEach
    void setUp() {
        service = new ContractServiceImpl(repository, mapper, projectRepository);
        owner = new User();
        owner.setId(1L);
    }

    @Test
    void createSetsOwner() {
        ContractDTO dto = new ContractDTO();
        Contract contract = new Contract();
        when(mapper.toEntity(dto)).thenReturn(contract);
        when(repository.save(contract)).thenReturn(contract);
        when(mapper.toDto(contract)).thenReturn(dto);

        assertSame(dto, service.createContract(dto, owner));
        assertSame(owner, contract.getCreatedBy());
    }

    @Test
    void getScopesLookupByOwner() {
        when(repository.findByIdAndCreatedBy(404L, owner)).thenReturn(Optional.empty());
        assertThrows(RecordNotFoundException.class, () -> service.getContract(404L, owner));
    }

    @Test
    void deleteScopesLookupByOwner() {
        Contract contract = new Contract();
        when(repository.findByIdAndCreatedBy(1L, owner)).thenReturn(Optional.of(contract));

        service.deleteContract(1L, owner);

        verify(repository).delete(contract);
    }

    @Test
    void updateRejectsUnauthorizedContract() {
        when(repository.findByIdAndCreatedBy(1L, owner)).thenReturn(Optional.empty());
        assertThrows(RecordNotFoundException.class,
                () -> service.updateContract(1L, new ContractDTO(), owner));
    }
}
