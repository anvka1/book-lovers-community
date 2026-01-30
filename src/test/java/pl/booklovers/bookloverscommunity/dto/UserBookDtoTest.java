package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserBookDtoTest {

    @Test
    void shouldSetAndGetAllFields() {

        UserBookDto dto = new UserBookDto();

        dto.setId(1L);
        dto.setBookId(10L);
        dto.setBookshelfId(20L);
        dto.setIsbn("123-456");
        dto.setBookAuthor("Tolkien");
        dto.setBookTitle("LOTR");
        dto.setBookshelfName("Favorites");

        assertEquals(1L, dto.getId());
        assertEquals(10L, dto.getBookId());
        assertEquals(20L, dto.getBookshelfId());
        assertEquals("123-456", dto.getIsbn());
        assertEquals("Tolkien", dto.getBookAuthor());
        assertEquals("LOTR", dto.getBookTitle());
        assertEquals("Favorites", dto.getBookshelfName());
    }
}
