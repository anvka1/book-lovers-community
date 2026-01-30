package pl.booklovers.bookloverscommunity.mapper;

import org.junit.jupiter.api.Test;
import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.Bookshelf;
import pl.booklovers.bookloverscommunity.entity.UserBook;

import static org.junit.jupiter.api.Assertions.*;

class UserBookMapperTest {

    @Test
    void shouldMapEntityToDto() {

        Author author = new Author();
        author.setName("Tolkien");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("LOTR");
        book.setAuthor(author);

        Bookshelf shelf = new Bookshelf();
        shelf.setId(2L);
        shelf.setName("Favorites");

        UserBook entity = new UserBook();
        entity.setId(10L);
        entity.setBook(book);
        entity.setBookshelf(shelf);

        UserBookDto dto = UserBookMapper.toDto(entity);

        assertEquals(10L, dto.getId());
        assertEquals(1L, dto.getBookId());
        assertEquals("LOTR", dto.getBookTitle());
        assertEquals("Tolkien", dto.getBookAuthor());
        assertEquals(2L, dto.getBookshelfId());
        assertEquals("Favorites", dto.getBookshelfName());
    }

    @Test
    void shouldMapEntityToDtoWithoutShelf() {

        Author author = new Author();
        author.setName("Rowling");

        Book book = new Book();
        book.setId(3L);
        book.setTitle("Harry Potter");
        book.setAuthor(author);

        UserBook entity = new UserBook();
        entity.setId(20L);
        entity.setBook(book);
        entity.setBookshelf(null);

        UserBookDto dto = UserBookMapper.toDto(entity);

        assertEquals(20L, dto.getId());
        assertEquals(3L, dto.getBookId());
        assertEquals("Harry Potter", dto.getBookTitle());
        assertEquals("Rowling", dto.getBookAuthor());

        assertNull(dto.getBookshelfId());
        assertNull(dto.getBookshelfName());
    }

    @Test
    void shouldMapToEntity() {

        Book book = new Book();
        Bookshelf shelf = new Bookshelf();

        UserBook entity = UserBookMapper.toEntity(book, shelf);

        assertEquals(book, entity.getBook());
        assertEquals(shelf, entity.getBookshelf());
    }
}
