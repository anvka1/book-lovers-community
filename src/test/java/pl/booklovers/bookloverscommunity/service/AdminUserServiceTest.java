package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminUserService service;

    // 🔥 coverage easy
    @Test
    void shouldReturnAllUsers() {

        when(userRepository.findAll())
                .thenReturn(List.of(new User(), new User()));

        List<User> result = service.getAllUsers();

        assertEquals(2, result.size());
    }

    // 🔥 block user
    @Test
    void shouldBlockUser() {

        User user = new User();
        user.setEnabled(true);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        service.blockUser(1L);

        assertFalse(user.isEnabled());
    }

    // 🔥 unblock user
    @Test
    void shouldUnblockUser() {

        User user = new User();
        user.setEnabled(false);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        service.unblockUser(1L);

        assertTrue(user.isEnabled());
    }

    // 🔥 branch coverage
    @Test
    void shouldThrowWhenBlockingMissingUser() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.blockUser(1L)
        );
    }
}
