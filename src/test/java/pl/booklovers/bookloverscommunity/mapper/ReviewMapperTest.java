package pl.booklovers.bookloverscommunity.mapper;

import org.junit.jupiter.api.Test;
import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.Review;
import pl.booklovers.bookloverscommunity.entity.User;

import static org.junit.jupiter.api.Assertions.*;

class ReviewMapperTest {

    @Test
    void shouldMapReviewToDto() {

        User user = new User();
        user.setId(1L);
        user.setUsername("reader");

        Book book = new Book();
        book.setId(2L);
        book.setTitle("Harry Potter");

        Review review = new Review();
        review.setId(10L);
        review.setUser(user);
        review.setBook(book);
        review.setRating(5);
        review.setComment("Great!");

        ReviewDto dto = ReviewMapper.toDto(review);

        assertEquals(10L, dto.getId());
        assertEquals(1L, dto.getUserId());
        assertEquals("reader", dto.getUsername());
        assertEquals(2L, dto.getBookId());
        assertEquals("Harry Potter", dto.getBookTitle());
        assertEquals(5, dto.getRating());
        assertEquals("Great!", dto.getComment());
    }

    @Test
    void shouldMapDtoToEntity() {

        ReviewDto dto = new ReviewDto();
        dto.setRating(4);
        dto.setComment("Nice");

        User user = new User();
        Book book = new Book();

        Review entity = ReviewMapper.toEntity(dto, user, book);

        assertEquals(user, entity.getUser());
        assertEquals(book, entity.getBook());
        assertEquals(4, entity.getRating());
        assertEquals("Nice", entity.getComment());
    }

    @Test
    void shouldUpdateExistingReview() {

        Review review = new Review();
        review.setRating(1);
        review.setComment("Bad");

        ReviewDto dto = new ReviewDto();
        dto.setRating(5);
        dto.setComment("Excellent");

        ReviewMapper.updateEntity(dto, review);

        assertEquals(5, review.getRating());
        assertEquals("Excellent", review.getComment());
    }
}
