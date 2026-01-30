package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.entity.UserRole;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private BookshelfService bookshelfService;

    @InjectMocks
    private UserService userService;

    // 🔥 czyści security context po każdym teście
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuthentication(String username) {
        var auth = new UsernamePasswordAuthenticationToken(username, null);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    // ===============================
    // getCurrentUserId
    // ===============================

    @Test
    void shouldReturnCurrentUserId() {

        mockAuthentication("john");

        User user = new User();
        user.setId(1L);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        Long id = userService.getCurrentUserId();

        assertEquals(1L, id);
    }

    @Test
    void shouldThrowWhenCurrentUserNotFound() {

        mockAuthentication("ghost");

        when(userRepository.findByUsername("ghost"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> userService.getCurrentUserId());
    }

    // ===============================
    // getCurrentUserIdOrNull
    // ===============================

    @Test
    void shouldReturnNullWhenUserNotFound() {

        mockAuthentication("ghost");

        when(userRepository.findByUsername("ghost"))
                .thenReturn(Optional.empty());

        assertNull(userService.getCurrentUserIdOrNull());
    }

    // ===============================
    // registerUser
    // ===============================

    @Test
    void shouldRegisterUser() {

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("mail@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");

        userService.registerUser("john", "mail@test.com", "pass");

        verify(userRepository).save(any(User.class));
        verify(bookshelfService).createSystemShelvesForUser(any(User.class));
    }

    @Test
    void shouldThrowWhenUsernameExists() {

        when(userRepository.existsByUsername("john"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                userService.registerUser("john", "mail", "pass"));
    }

    @Test
    void shouldThrowWhenEmailExists() {

        when(userRepository.existsByUsername("john"))
                .thenReturn(false);

        when(userRepository.existsByEmail("mail"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                userService.registerUser("john", "mail", "pass"));
    }

    // ===============================
    // updateProfile
    // ===============================

    @Test
    void shouldUpdateProfile() {

        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.updateProfile(1L, "avatar", "bio", 20);

        assertEquals("avatar", user.getAvatarUrl());
        assertEquals("bio", user.getBio());
        assertEquals(20, user.getReadingGoal());
    }

    @Test
    void shouldThrowWhenUpdatingMissingUser() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () ->
                userService.updateProfile(1L, "a", "b", 1));
    }

    // ===============================
    // deleteCurrentUser
    // ===============================

    @Test
    void shouldDeleteCurrentUser() {

        mockAuthentication("john");

        User user = new User();
        user.setId(5L);

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        userService.deleteCurrentUser();

        verify(userRepository).deleteById(5L);
    }

    // ===============================
    // getCurrentUserProfile
    // ===============================

    @Test
    void shouldReturnUserProfileDto() {

        mockAuthentication("john");

        User user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setEmail("mail");
        user.setRole(UserRole.USER);
        user.setJoinedAt(LocalDate.now());

        when(userRepository.findByUsername("john"))
                .thenReturn(Optional.of(user));

        var dto = userService.getCurrentUserProfile();

        assertEquals("john", dto.getUsername());
        assertEquals("mail", dto.getEmail());
    }
}
