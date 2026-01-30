package pl.booklovers.bookloverscommunity.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.service.UserBookService;
import pl.booklovers.bookloverscommunity.service.UserService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user-books")
public class UserBookRestController {

    private final UserBookService userBookService;
    private final UserService userService;

    /**
     * GET /api/v1/user-books/me
     * Lista wszystkich książek aktualnego użytkownika
     * opcjonalnie: ?shelfId=
     */
    @GetMapping("/me")
    public ResponseEntity<List<UserBookDto>> getMyBooks(
            @RequestParam(required = false) Long shelfId
    ) {
        Long userId = userService.getCurrentUserId();

        List<UserBookDto> result = (shelfId == null)
                ? userBookService.getUserBooks(userId)
                : userBookService.getBooksOnShelf(userId, shelfId);

        return ResponseEntity.ok(result);
    }

    /**
     * POST /api/v1/user-books/me
     * Dodanie książki na półkę
     */
    @PostMapping("/me")
    public ResponseEntity<Void> addBookToShelf(
            @Valid @RequestBody UserBookDto dto
    ) {
        Long userId = userService.getCurrentUserId();

        userBookService.addBookToShelf(
                userId,
                dto.getBookId(),
                dto.getBookshelfId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * PUT /api/v1/user-books/me/{userBookId}
     * Przeniesienie książki na inną półkę
     */
    @PutMapping("/me/{userBookId}")
    public ResponseEntity<Void> moveBook(
            @PathVariable Long userBookId,
            @RequestParam Long targetShelfId
    ) {
        Long userId = userService.getCurrentUserId();
        userBookService.moveBook(userId, userBookId, targetShelfId);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/v1/user-books/me/{userBookId}
     * Usunięcie książki z półki
     */
    @DeleteMapping("/me/{userBookId}")
    public ResponseEntity<Void> removeBook(
            @PathVariable Long userBookId
    ) {
        Long userId = userService.getCurrentUserId();
        userBookService.removeBook(userId, userBookId);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/v1/user-books/books/{bookId}/readers
     * Liczba czytelników danej książki
     */
    @GetMapping("/books/{bookId}/readers")
    public ResponseEntity<Integer> getReadersCount(
            @PathVariable Long bookId
    ) {
        return ResponseEntity.ok(userBookService.getReadersCount(bookId));
    }
}
