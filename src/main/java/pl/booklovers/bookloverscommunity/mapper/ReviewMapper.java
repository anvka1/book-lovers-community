package pl.booklovers.bookloverscommunity.mapper;

import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;
import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.Review;
import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.repository.ReviewRepository;

import java.util.List;

public class ReviewMapper {

    private ReviewRepository reviewRepository;

    /**
     * Konwersja encja -> DTO
     */
    public static ReviewDto toDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setBookId(review.getBook().getId());
        dto.setUserId(review.getUser().getId());
        dto.setUsername(review.getUser().getUsername());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());

        // ⭐ NOWE:
        dto.setBookTitle(review.getBook().getTitle());

        return dto;
    }


    /**
     * Konwersja DTO -> encja (tworzenie nowej)
     */
    public static Review toEntity(ReviewDto dto, User user, Book book) {
        Review entity = new Review();

        entity.setUser(user);
        entity.setBook(book);
        entity.setRating(dto.getRating());
        entity.setComment(dto.getComment());

        return entity;
    }

    /**
     * Aktualizacja istniejącej encji na podstawie DTO
     */
    public static void updateEntity(ReviewDto dto, Review review) {
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
    }

    public List<RatingDistributionRow> getRatingDistribution(Long bookId) {
        List<Object[]> raw = reviewRepository.getRatingDistributionRaw(bookId);

        return raw.stream()
                .map(r -> new RatingDistributionRow(
                        ((Number) r[0]).intValue(),
                        ((Number) r[1]).longValue()
                ))
                .toList();
    }

}
