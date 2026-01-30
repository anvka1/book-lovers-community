package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.entity.UserRole;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl service;

    // ✅ HAPPY PATH
    @Test
    void shouldLoadUserByUsername() {

        User user = new User();
        user.setUsername("john");
        user.setPassword("secret");
        user.setEnabled(true);
        user.setRole(UserRole.USER);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("john");

        assertEquals("john", details.getUsername());
        assertEquals("secret", details.getPassword());
        assertTrue(details.isEnabled());

        // 🔥 branch → authorities
        assertTrue(
                details.getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_USER"))
        );
    }

    // ✅ EXCEPTION PATH (mega ważny branch!)
    @Test
    void shouldThrowWhenUserNotFound() {

        when(userRepository.findByUsername("ghost"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("ghost")
        );
    }

    // ✅ DISABLED USER branch
    @Test
    void shouldReturnDisabledUser() {

        User user = new User();
        user.setUsername("john");
        user.setPassword("secret");
        user.setEnabled(false);
        user.setRole(UserRole.ADMIN);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("john");

        assertFalse(details.isEnabled());

        // sprawdzamy ROLE_ADMIN branch
        assertTrue(
                details.getAuthorities()
                        .stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
        );
    }
}
