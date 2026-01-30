package pl.booklovers.bookloverscommunity.mapper;

import org.junit.jupiter.api.Test;
import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.BookCategory;

import static org.junit.jupiter.api.Assertions.*;

class BookMapperTest {

    @Test
    void shouldMapBookToDtoWithAuthor() {

        Author author = new Author();
        author.setId(1L);
        author.setName("Tolkien");

        Book book = new Book();
        book.setId(10L);
        book.setTitle("LOTR");
        book.setCategory(BookCategory.FANTASY);
        book.setPublicationYear(1954);
        book.setIsbn("123");
        book.setAuthor(author);

        BookDto dto = BookMapper.toDto(book);

        assertEquals(10L, dto.getId());
        assertEquals("LOTR", dto.getTitle());
        assertEquals("FANTASY", dto.getCategory());
        assertEquals(1954, dto.getPublicationYear());
        assertEquals("123", dto.getIsbn());
        assertEquals(1L, dto.getAuthorId());
        assertEquals("Tolkien", dto.getAuthorName());
    }

    @Test
    void shouldMapBookToDtoWithoutAuthor() {

        Book book = new Book();
        book.setId(2L);
        book.setTitle("No Author");
        book.setCategory(BookCategory.FANTASY);
        book.setPublicationYear(2000);
        book.setIsbn("xyz");

        BookDto dto = BookMapper.toDto(book);

        assertNull(dto.getAuthorId());
        assertNull(dto.getAuthorName());
    }

    @Test
    void shouldMapDtoToEntity() {

        BookDto dto = new BookDto();
        dto.setTitle("Witcher");
        dto.setPublicationYear(1990);
        dto.setIsbn("abc");
        dto.setCategory("FANTASY");

        Author author = new Author();
        author.setId(5L);

        Book book = BookMapper.toEntity(dto, author);

        assertEquals("Witcher", book.getTitle());
        assertEquals(1990, book.getPublicationYear());
        assertEquals("abc", book.getIsbn());
        assertEquals(BookCategory.FANTASY, book.getCategory());
        assertEquals(author, book.getAuthor());
    }

    @Test
    void shouldMapDtoToEntityWithoutCategory() {

        BookDto dto = new BookDto();
        dto.setTitle("No category");

        Author author = new Author();

        Book book = BookMapper.toEntity(dto, author);

        assertNull(book.getCategory());
    }

    @Test
    void shouldUpdateEntity() {

        Book book = new Book();
        book.setTitle("Old");

        BookDto dto = new BookDto();
        dto.setTitle("New");
        dto.setPublicationYear(2020);
        dto.setIsbn("999");
        dto.setCategory("FANTASY");

        Author author = new Author();

        BookMapper.updateEntity(book, dto, author);

        assertEquals("New", book.getTitle());
        assertEquals(2020, book.getPublicationYear());
        assertEquals("999", book.getIsbn());
        assertEquals(BookCategory.FANTASY, book.getCategory());
        assertEquals(author, book.getAuthor());
    }

    @Test
    void shouldUpdateEntityWithoutCategory() {

        Book book = new Book();
        book.setCategory(BookCategory.FANTASY);

        BookDto dto = new BookDto(); // category null
        Author author = new Author();

        BookMapper.updateEntity(book, dto, author);

        // category NIE powinna się zmienić
        assertEquals(BookCategory.FANTASY, book.getCategory());
    }
}
