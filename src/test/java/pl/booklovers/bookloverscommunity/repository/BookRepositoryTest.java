package pl.booklovers.bookloverscommunity.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.BookCategory;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

@DataJpaTest(properties = "spring.sql.init.mode=never")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    // ⭐ NAJWAŻNIEJSZY TEST
    @Test
    void shouldSaveAndFindBook() {

        Author author = new Author();
        author.setName("Test Author");
        authorRepository.save(author);

        Book book = new Book();
        book.setTitle("Spring Boot Guide");
        book.setIsbn("123456");
        book.setAuthor(author);
        book.setPublicationYear(2020);
        book.setCategory(BookCategory.FANTASY);


        bookRepository.save(book);

        var found = bookRepository.findById(book.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle())
                .isEqualTo("Spring Boot Guide");
    }

    // ⭐ wygląda bardzo PRO przez custom query 😄
    @Test
    void shouldFindBooksBySearchQuery() {

        Author author = new Author();
        author.setName("Tolkien");
        authorRepository.save(author);

        Book book = new Book();
        book.setTitle("Lord of the Rings");
        book.setIsbn("999");
        book.setAuthor(author);
        book.setCategory(BookCategory.FANTASY); // ✅ DODAJ TO


        bookRepository.save(book);

        List<Book> result = bookRepository.search("lord");

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getTitle())
                .containsIgnoringCase("lord");
    }
}
