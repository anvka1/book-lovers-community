package pl.booklovers.bookloverscommunity.controller.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.BookshelfDto;
import pl.booklovers.bookloverscommunity.dto.CreateShelfDto;
import pl.booklovers.bookloverscommunity.service.BookshelfService;
import pl.booklovers.bookloverscommunity.service.UserService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/shelves")
public class BookshelfRestController {

    private final BookshelfService bookshelfService;
    private final UserService userService;

    /**
     * GET /api/v1/shelves/me
     * Lista półek aktualnego użytkownika
     */
    @GetMapping("/me")
    public ResponseEntity<List<BookshelfDto>> getMyShelves() {
        Long userId = userService.getCurrentUserId();
        return ResponseEntity.ok(bookshelfService.getUserShelves(userId));
    }

    /**
     * GET /api/v1/shelves/{id}
     * Pobranie jednej półki (jeśli należy do usera)
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookshelfDto> getShelfById(
            @PathVariable Long id
    ) {
        BookshelfDto shelf = bookshelfService.getShelfById(id);
        Long userId = userService.getCurrentUserId();

        if (!shelf.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(shelf);
    }

    /**
     * POST /api/v1/shelves/me
     * Utworzenie nowej półki CUSTOM
     */
    @PostMapping("/me")
    public ResponseEntity<Void> createShelf(
            @Valid @RequestBody CreateShelfDto dto
    ) {
        Long userId = userService.getCurrentUserId();
        bookshelfService.createShelf(userId, dto.getName());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * DELETE /api/v1/shelves/{id}
     * Usunięcie półki CUSTOM
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShelf(
            @PathVariable Long id
    ) {
        BookshelfDto shelf = bookshelfService.getShelfById(id);
        Long userId = userService.getCurrentUserId();

        if (!shelf.getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        bookshelfService.deleteShelf(id);
        return ResponseEntity.noContent().build();
    }
}
