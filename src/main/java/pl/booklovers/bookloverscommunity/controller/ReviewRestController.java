package pl.booklovers.bookloverscommunity.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;
import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.service.ReviewService;
import pl.booklovers.bookloverscommunity.service.UserService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reviews")
public class ReviewRestController {

    private final ReviewService reviewService;
    private final UserService userService;

    /**
     * GET /api/v1/reviews/books/{bookId}
     * Lista recenzji dla książki
     */
    @GetMapping("/books/{bookId}")
    public ResponseEntity<List<ReviewDto>> getReviewsForBook(
            @PathVariable Long bookId
    ) {
        return ResponseEntity.ok(reviewService.getReviewsForBook(bookId));
    }

    /**
     * GET /api/v1/reviews/books/{bookId}/stats
     * Średnia, liczba recenzji, rozkład ocen
     */
    @GetMapping("/books/{bookId}/stats")
    public ResponseEntity<?> getBookReviewStats(
            @PathVariable Long bookId
    ) {
        return ResponseEntity.ok(
                new Object() {
                    public final Double avgRating = reviewService.getAverageRating(bookId);
                    public final Long reviewCount = reviewService.getReviewCount(bookId);
                    public final List<RatingDistributionRow> distribution =
                            reviewService.getRatingDistribution(bookId);
                }
        );
    }

    /**
     * POST /api/v1/reviews/books/{bookId}
     * Dodanie recenzji przez aktualnego użytkownika
     */
    @PostMapping("/books/{bookId}")
    public ResponseEntity<Void> createReview(
            @PathVariable Long bookId,
            @RequestParam int rating,
            @RequestParam(required = false) String comment
    ) {
        Long userId = userService.getCurrentUserId();
        reviewService.createReview(userId, bookId, rating, comment);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * PUT /api/v1/reviews/{reviewId}
     * Edycja recenzji (tylko autor)
     */
    @PutMapping("/{reviewId}")
    public ResponseEntity<Void> updateReview(
            @PathVariable Long reviewId,
            @RequestParam int rating,
            @RequestParam(required = false) String comment
    ) {
        Long userId = userService.getCurrentUserId();
        reviewService.updateReview(reviewId, userId, rating, comment);
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/v1/reviews/{reviewId}
     * Usunięcie własnej recenzji
     */
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long reviewId
    ) {
        Long userId = userService.getCurrentUserId();
        reviewService.deleteReview(reviewId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/v1/reviews/admin
     * Lista wszystkich recenzji (ADMIN)
     */
    @GetMapping("/admin")
    public ResponseEntity<List<ReviewDto>> adminGetAll() {
        return ResponseEntity.ok(reviewService.adminFindAll());
    }

    /**
     * DELETE /api/v1/reviews/admin/{reviewId}
     * Usunięcie recenzji przez ADMINA
     */
    @DeleteMapping("/admin/{reviewId}")
    public ResponseEntity<Void> adminDelete(
            @PathVariable Long reviewId
    ) {
        reviewService.adminDelete(reviewId);
        return ResponseEntity.noContent().build();
    }
}
