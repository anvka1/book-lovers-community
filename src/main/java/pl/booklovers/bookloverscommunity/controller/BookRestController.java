package pl.booklovers.bookloverscommunity.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.service.BookService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/books")
public class BookRestController {

    private final BookService bookService;

    /**
     * GET /api/v1/books?page=0&size=10
     * Lista książek z paginacją
     */
    @GetMapping
    public ResponseEntity<Page<BookDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        List<BookDto> all = bookService.getAllBooksWithRatings();

        int start = Math.min(page * size, all.size());
        int end = Math.min(start + size, all.size());

        Page<BookDto> result = new PageImpl<>(
                all.subList(start, end),
                PageRequest.of(page, size),
                all.size()
        );

        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/v1/books/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(bookService.getBookById(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /api/v1/books/search?query=harry
     */
    @GetMapping("/search")
    public ResponseEntity<List<BookDto>> search(
            @RequestParam String query
    ) {
        return ResponseEntity.ok(bookService.searchBooksWithRatings(query));
    }

    /**
     * GET /api/v1/books/popular
     */
    @GetMapping("/popular")
    public ResponseEntity<List<BookDto>> popular() {
        return ResponseEntity.ok(bookService.findPopularBooks());
    }

    /**
     * GET /api/v1/books/top-rated
     */
    @GetMapping("/top-rated")
    public ResponseEntity<List<BookDto>> topRated() {
        return ResponseEntity.ok(bookService.findTopRatedBooks());
    }

    // =====================
    // ADMIN CRUD
    // =====================

    /**
     * POST /api/v1/books
     */
    @PostMapping
    public ResponseEntity<Void> create(
            @Valid @RequestBody BookDto dto
    ) {
        bookService.adminCreateBook(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * PUT /api/v1/books/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @Valid @RequestBody BookDto dto
    ) {
        dto.setId(id);
        bookService.adminUpdateBook(dto);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/v1/books/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.adminDeleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
