package osu.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import osu.exception.RecordNotFoundException;
import osu.user.model.User;
import osu.user.repository.UserRepository;
import osu.user.service.UserServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock UserRepository repository;
    private UserServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserServiceImpl(repository);
    }

    @Test
    void getUserReturnsEntity() {
        User user = new User();
        user.setId(7L);
        when(repository.findById(7L)).thenReturn(Optional.of(user));

        assertSame(user, service.getUserById(7L));
    }

    @Test
    void getUserRejectsMissingEntity() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(RecordNotFoundException.class, () -> service.getUserById(404L));
    }

    @Test
    void updatePreservesIdAndStoresIsActive() {
        User existing = new User();
        existing.setId(7L);
        existing.setEmail("old@example.com");
        existing.setIsActive(false);

        User changes = new User();
        changes.setId(999L);
        changes.setEmail("new@example.com");
        changes.setIsActive(true);

        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        User updated = service.updateUser(7L, changes);

        assertEquals(7L, updated.getId());
        assertEquals("new@example.com", updated.getEmail());
        assertTrue(updated.isEnabled());
    }

    @Test
    void deleteRejectsMissingUser() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(RecordNotFoundException.class, () -> service.deleteUser(404L));
        verify(repository, never()).delete(any());
    }
}
