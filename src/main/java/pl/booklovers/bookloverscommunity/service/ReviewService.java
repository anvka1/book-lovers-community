package pl.booklovers.bookloverscommunity.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;
import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.Review;
import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.jdbc.ReviewJdbcDao;
import pl.booklovers.bookloverscommunity.mapper.ReviewMapper;
import pl.booklovers.bookloverscommunity.repository.BookRepository;
import pl.booklovers.bookloverscommunity.repository.ReviewRepository;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final ReviewJdbcDao reviewJdbcDao;

    /**
     * Dodaje recenzję — tylko jedna per user+book.
     */
    @Transactional
    public void createReview(Long userId, Long bookId, int rating, String comment) {

        // sprawdzenie czy już istnieje
        if (reviewRepository.findByUserIdAndBookId(userId, bookId).isPresent()) {
            throw new IllegalStateException("User already reviewed this book");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Review review = new Review();
        review.setUser(user);
        review.setBook(book);
        review.setRating(rating);
        review.setComment(comment);

        reviewRepository.save(review);
    }


    /**
     * Edycja recenzji — tylko przez autora.
     */
    @Transactional
    public void updateReview(Long reviewId, Long userId, int rating, String comment) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new SecurityException("You cannot edit someone else's review");
        }

        review.setRating(rating);
        review.setComment(comment);

        reviewRepository.save(review);
    }


    /**
     * Pobiera recenzję użytkownika dla książki (do logiki edycji).
     */
    public ReviewDto getUserReviewForBook(Long userId, Long bookId) {
        return reviewRepository.findByUserIdAndBookId(userId, bookId)
                .map(ReviewMapper::toDto)
                .orElse(null);
    }

    /**
     * Pobiera recenzję po ID (do formularza edycji).
     */
    public ReviewDto getById(Long id) {
        Review r = reviewRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Review not found"));

        return ReviewMapper.toDto(r);
    }

    /**
     * Pobiera wszystkie recenzje danej książki.
     */
    public List<ReviewDto> getReviewsForBook(Long bookId) {
        return reviewRepository.findAllByBookId(bookId)
                .stream()
                .map(ReviewMapper::toDto)
                .toList();
    }

    public Double getAverageRating(Long bookId) {
        return reviewRepository.getAverageRating(bookId);
    }

    public Long getReviewCount(Long bookId) {
        return reviewRepository.getReviewCount(bookId);
    }

    @Transactional
    public void deleteReview(Long reviewId, Long userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        // zabezpieczenie — użytkownik może usunąć tylko swoją recenzję
        if (!review.getUser().getId().equals(userId)) {
            throw new SecurityException("Cannot delete someone else's review");
        }

        reviewRepository.delete(review);
    }

    public List<RatingDistributionRow> getRatingDistribution(Long bookId) {
        return reviewJdbcDao.getRatingDistribution(bookId);
    }


    //OBSŁUGA RECENZJI PRZEZ ADMINA
    public List<ReviewDto> adminFindAll() {
        return reviewRepository.findAllWithUserAndBook()
                .stream()
                .map(r -> {
                    ReviewDto dto = new ReviewDto();
                    dto.setId(r.getId());
                    dto.setUserId(r.getUser().getId());
                    dto.setUsername(r.getUser().getUsername());
                    dto.setBookId(r.getBook().getId());
                    dto.setBookTitle(r.getBook().getTitle());
                    dto.setRating(r.getRating());
                    dto.setComment(r.getComment());
                    return dto;
                })
                .toList();
    }

    @Transactional
    public void adminDelete(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }





}
