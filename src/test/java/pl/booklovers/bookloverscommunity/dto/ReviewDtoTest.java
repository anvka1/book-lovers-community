package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReviewDtoTest {

    @Test
    void shouldCreateDtoUsingAllArgsConstructor() {

        ReviewDto dto = new ReviewDto(
                1L,
                2L,
                3L,
                "user123",
                8,
                "Great book!",
                "Hobbit"
        );

        assertEquals(1L, dto.getId());
        assertEquals(2L, dto.getBookId());
        assertEquals(3L, dto.getUserId());
        assertEquals("user123", dto.getUsername());
        assertEquals(8, dto.getRating());
        assertEquals("Great book!", dto.getComment());
        assertEquals("Hobbit", dto.getBookTitle());
    }

    @Test
    void shouldSetFieldsUsingSetters() {

        ReviewDto dto = new ReviewDto();

        dto.setId(5L);
        dto.setBookId(6L);
        dto.setUserId(7L);
        dto.setUsername("tester");
        dto.setRating(9);
        dto.setComment("Amazing!");
        dto.setBookTitle("Silmarillion");

        assertEquals(5L, dto.getId());
        assertEquals(6L, dto.getBookId());
        assertEquals(7L, dto.getUserId());
        assertEquals("tester", dto.getUsername());
        assertEquals(9, dto.getRating());
        assertEquals("Amazing!", dto.getComment());
        assertEquals("Silmarillion", dto.getBookTitle());
    }
}
