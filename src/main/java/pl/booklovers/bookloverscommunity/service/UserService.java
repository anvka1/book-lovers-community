package pl.booklovers.bookloverscommunity.service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.booklovers.bookloverscommunity.dto.UserDto;
import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.entity.UserRole;
import pl.booklovers.bookloverscommunity.repository.BookshelfRepository;
import pl.booklovers.bookloverscommunity.repository.ReviewRepository;
import pl.booklovers.bookloverscommunity.repository.UserBookRepository;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BookshelfService bookshelfService;
    private final UserBookRepository userBookRepository;
    private final ReviewRepository reviewRepository;
    private final BookshelfRepository bookshelfRepository;


    public Long getCurrentUserId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

    public Long getCurrentUserIdOrNull() {
        try {
            return getCurrentUserId();
        } catch (Exception e) {
            return null;
        }
    }

    public UserDto getCurrentUserProfile() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return toDto(user);
    }

    @Transactional
    public void registerUser(String username, String email, String password) {

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(UserRole.USER);
        user.setPassword(passwordEncoder.encode(password));
        user.setJoinedAt(LocalDate.now());
        user.setBooksReadThisYear(0);
        user.setEnabled(true);

        userRepository.save(user);

        bookshelfService.createSystemShelvesForUser(user);
    }

    @Transactional
    public void updateProfile(Long userId, String avatarUrl, String bio, Integer readingGoal) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("User not found"));

        user.setAvatarUrl(avatarUrl);
        user.setBio(bio);
        user.setReadingGoal(readingGoal);
        // save niepotrzebny — JPA zapisze automatycznie
    }

    @Transactional
    public void deleteCurrentUser() {
        Long userId = getCurrentUserId();
        userRepository.deleteById(userId);
    }

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setBio(user.getBio());
        dto.setReadingGoal(user.getReadingGoal());
        dto.setBooksReadThisYear(user.getBooksReadThisYear());
        dto.setJoinedAt(user.getJoinedAt());
        return dto;
    }
}
