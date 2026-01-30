package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookshelfDtoTest {

    @Test
    void shouldSetAndGetFields() {

        BookshelfDto dto = new BookshelfDto();

        dto.setId(1L);
        dto.setName("Favorites");
        dto.setType("PRIVATE");

        assertEquals(1L, dto.getId());
        assertEquals("Favorites", dto.getName());
        assertEquals("PRIVATE", dto.getType());
    }
}
