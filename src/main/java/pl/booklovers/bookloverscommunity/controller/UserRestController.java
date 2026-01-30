package pl.booklovers.bookloverscommunity.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.RegisterUserDto;
import pl.booklovers.bookloverscommunity.dto.UserDto;
import pl.booklovers.bookloverscommunity.service.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserRestController {

    private final UserService userService;

    /**
     * GET /api/v1/users/me
     * Profil aktualnie zalogowanego użytkownika
     */
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    /**
     * POST /api/v1/users
     * Rejestracja nowego użytkownika
     */
    @PostMapping
    public ResponseEntity<Void> registerUser(
            @Valid @RequestBody RegisterUserDto dto
    ) {
        userService.registerUser(
                dto.getUsername(),
                dto.getEmail(),
                dto.getPassword()
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * PUT /api/v1/users/me
     * Aktualizacja profilu aktualnego użytkownika
     */
    @PutMapping("/me")
    public ResponseEntity<Void> updateProfile(
            @RequestParam(required = false) String avatarUrl,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) Integer readingGoal
    ) {
        Long userId = userService.getCurrentUserId();
        userService.updateProfile(userId, avatarUrl, bio, readingGoal);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/v1/users/me
     * Usunięcie konta aktualnego użytkownika
     */
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount() {
        userService.deleteCurrentUser();
        return ResponseEntity.noContent().build();
    }
}
