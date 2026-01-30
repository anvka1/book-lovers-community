package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

class BookDtoTest {

    @Test
    void shouldCreateBookDtoUsingAllArgsConstructor() {

        BookDto dto = new BookDto(
                1L,
                "Hobbit",
                "Fantasy",
                1937,
                "1234567890",
                10L,
                "Tolkien",
                4.5,
                100L
        );

        assertThat(dto.getId(), equalTo(1L));
        assertThat(dto.getTitle(), equalTo("Hobbit"));
        assertThat(dto.getCategory(), equalTo("Fantasy"));
        assertThat(dto.getPublicationYear(), equalTo(1937));
        assertThat(dto.getIsbn(), equalTo("1234567890"));
        assertThat(dto.getAuthorId(), equalTo(10L));
        assertThat(dto.getAuthorName(), equalTo("Tolkien"));
        assertThat(dto.getAvgRating(), equalTo(4.5));
        assertThat(dto.getReviewCount(), equalTo(100L));
    }
}
