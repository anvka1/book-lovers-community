package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.Review;
import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.jdbc.ReviewJdbcDao;
import pl.booklovers.bookloverscommunity.repository.BookRepository;
import pl.booklovers.bookloverscommunity.repository.ReviewRepository;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookRepository bookRepository;
    @Mock private ReviewJdbcDao reviewJdbcDao;

    @InjectMocks
    private ReviewService service;

    // helper
    private User user(Long id) {
        User u = new User();
        u.setId(id);
        u.setUsername("john");
        return u;
    }

    private Book book(Long id) {
        Book b = new Book();
        b.setId(id);
        b.setTitle("Book");
        return b;
    }

    private Review review(User u, Book b) {
        Review r = new Review();
        r.setId(1L);
        r.setUser(u);
        r.setBook(b);
        r.setRating(5);
        return r;
    }

    // =================================
    // CREATE
    // =================================

    @Test
    void shouldCreateReview() {

        when(reviewRepository.findByUserIdAndBookId(1L, 2L))
                .thenReturn(Optional.empty());

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user(1L)));

        when(bookRepository.findById(2L))
                .thenReturn(Optional.of(book(2L)));

        service.createReview(1L, 2L, 5, "great");

        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void shouldThrowWhenReviewAlreadyExists() {

        when(reviewRepository.findByUserIdAndBookId(1L, 2L))
                .thenReturn(Optional.of(new Review()));

        assertThrows(IllegalStateException.class, () ->
                service.createReview(1L, 2L, 5, "dup"));
    }

    @Test
    void shouldThrowWhenUserMissing() {

        when(reviewRepository.findByUserIdAndBookId(any(), any()))
                .thenReturn(Optional.empty());

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.createReview(1L, 2L, 5, "x"));
    }

    // =================================
    // UPDATE
    // =================================

    @Test
    void shouldUpdateReview() {

        User user = user(1L);
        Review review = review(user, book(2L));

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        service.updateReview(1L, 1L, 3, "updated");

        assertEquals(3, review.getRating());
        assertEquals("updated", review.getComment());

        verify(reviewRepository).save(review);
    }

    @Test
    void shouldThrowWhenUpdatingOtherUsersReview() {

        User owner = user(99L);
        Review review = review(owner, book(1L));

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        assertThrows(SecurityException.class, () ->
                service.updateReview(1L, 1L, 5, "hack"));
    }

    // =================================
    // GET USER REVIEW
    // =================================

    @Test
    void shouldReturnUserReviewDto() {

        Review review = review(user(1L), book(2L));

        when(reviewRepository.findByUserIdAndBookId(1L, 2L))
                .thenReturn(Optional.of(review));

        assertNotNull(service.getUserReviewForBook(1L, 2L));
    }

    @Test
    void shouldReturnNullWhenUserReviewMissing() {

        when(reviewRepository.findByUserIdAndBookId(any(), any()))
                .thenReturn(Optional.empty());

        assertNull(service.getUserReviewForBook(1L, 2L));
    }

    // =================================
    // GET BY ID
    // =================================

    @Test
    void shouldReturnReviewById() {

        Review review = review(user(1L), book(2L));

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        assertNotNull(service.getById(1L));
    }

    @Test
    void shouldThrowWhenReviewNotFound() {

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.getById(1L));
    }

    // =================================
    // DELETE
    // =================================

    @Test
    void shouldDeleteReview() {

        Review review = review(user(1L), book(2L));

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        service.deleteReview(1L, 1L);

        verify(reviewRepository).delete(review);
    }

    @Test
    void shouldThrowWhenDeletingOthersReview() {

        Review review = review(user(99L), book(2L));

        when(reviewRepository.findById(1L))
                .thenReturn(Optional.of(review));

        assertThrows(SecurityException.class, () ->
                service.deleteReview(1L, 1L));
    }

    // =================================
    // STATS
    // =================================

    @Test
    void shouldReturnAverageRating() {

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(4.5);

        assertEquals(4.5, service.getAverageRating(1L));
    }

    @Test
    void shouldReturnReviewCount() {

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(10L);

        assertEquals(10L, service.getReviewCount(1L));
    }

    @Test
    void shouldReturnRatingDistribution() {

        when(reviewJdbcDao.getRatingDistribution(1L))
                .thenReturn(List.of(new RatingDistributionRow(5, 10L)));

        assertEquals(1,
                service.getRatingDistribution(1L).size());
    }

    // =================================
    // ADMIN
    // =================================

    @Test
    void shouldReturnAllReviewsForAdmin() {

        Review review = review(user(1L), book(2L));

        when(reviewRepository.findAllWithUserAndBook())
                .thenReturn(List.of(review));

        assertEquals(1, service.adminFindAll().size());
    }

    @Test
    void shouldDeleteAsAdmin() {

        service.adminDelete(5L);

        verify(reviewRepository).deleteById(5L);
    }
}
