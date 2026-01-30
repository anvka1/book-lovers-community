package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.BookCategory;
import pl.booklovers.bookloverscommunity.repository.AuthorRepository;
import pl.booklovers.bookloverscommunity.repository.BookRepository;
import pl.booklovers.bookloverscommunity.repository.ReviewRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceFakeTest {

    @Mock private BookRepository bookRepository;
    @Mock private ReviewRepository reviewRepository;
    @Mock private AuthorRepository authorRepository;

    @InjectMocks
    private BookService service;

    private Book book(Long id) {

        Author author = new Author();
        author.setId(1L);
        author.setName("Test Author");

        Book book = new Book();
        book.setId(id);
        book.setTitle("Test Book");
        book.setAuthor(author);

        // 🔥 TO JEST KLUCZOWE
        book.setCategory(BookCategory.FANTASY);

        book.setPublicationYear(2020);

        return book;
    }

    private Author author() {
        Author author = new Author();
        author.setId(1L);
        author.setName("Test Author");
        return author;
    }


    // =================================
    // GET ALL WITH RATINGS
    // =================================

    @Test
    void shouldReturnBooksWithRatings() {

        Book book = book(1L);

        when(bookRepository.findAll())
                .thenReturn(List.of(book));

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(4.5);

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(10L);

        List<BookDto> result = service.getAllBooksWithRatings();

        assertEquals(1, result.size());
        assertEquals(4.5, result.get(0).getAvgRating());
        assertEquals(10L, result.get(0).getReviewCount());
    }

    // 🔥 NULL branch
    @Test
    void shouldReturnZeroWhenRatingsNull() {

        Book book = book(1L);

        when(bookRepository.findAll())
                .thenReturn(List.of(book));

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(null);

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(null);

        BookDto dto = service.getAllBooksWithRatings().get(0);

        assertEquals(0.0, dto.getAvgRating());
        assertEquals(0L, dto.getReviewCount());
    }

    // =================================
    // GET BY ID
    // =================================

    @Test
    void shouldReturnBookById() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book(1L)));

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(5.0);

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(2L);

        BookDto dto = service.getBookById(1L);

        assertEquals(5.0, dto.getAvgRating());
    }

    @Test
    void shouldThrowWhenBookNotFound() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.getBookById(1L));
    }

    // =================================
    // SEARCH
    // =================================

    @Test
    void shouldSearchBooks() {

        when(bookRepository.search("harry"))
                .thenReturn(List.of(book(1L)));

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(4.0);

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(5L);

        assertEquals(1,
                service.searchBooksWithRatings("harry").size());
    }

    // =================================
    // POPULAR
    // =================================

    @Test
    void shouldReturnPopularBooks() {

        when(reviewRepository.findMostReviewedBooks())
                .thenReturn(java.util.Collections.singletonList(
                        new Object[]{1L, 50L}
                ));

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book(1L)));

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(4.8);

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(50L); // 🔥 dodaj to (ważne!)

        List<BookDto> result = service.findPopularBooks();

        assertEquals(1, result.size());
        assertEquals(50L, result.get(0).getReviewCount());
    }


    // =================================
    // TOP RATED
    // =================================

    @Test
    void shouldReturnTopRatedBooks() {

        when(reviewRepository.findBestRatedBooks())
                .thenReturn(java.util.Collections.singletonList(
                        new Object[]{1L, 4.9}
                ));

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book(1L)));

        when(reviewRepository.getReviewCount(1L))
                .thenReturn(20L);

        when(reviewRepository.getAverageRating(1L))
                .thenReturn(4.9); // 🔥 dla spójności

        List<BookDto> result = service.findTopRatedBooks();

        assertEquals(1, result.size());
        assertEquals(4.9, result.get(0).getAvgRating());
    }


    // =================================
    // ADMIN CREATE
    // =================================

    @Test
    void shouldCreateBookAsAdmin() {

        BookDto dto = new BookDto();
        dto.setAuthorId(1L);

        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(author()));

        service.adminCreateBook(dto);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void shouldThrowWhenAuthorMissing() {

        BookDto dto = new BookDto();
        dto.setAuthorId(1L);

        when(authorRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.adminCreateBook(dto));
    }

    // =================================
    // ADMIN UPDATE
    // =================================

    @Test
    void shouldUpdateBook() {

        BookDto dto = new BookDto();
        dto.setId(1L);
        dto.setAuthorId(1L);

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book(1L)));

        when(authorRepository.findById(1L))
                .thenReturn(Optional.of(author()));

        service.adminUpdateBook(dto);

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void shouldThrowWhenUpdatingMissingBook() {

        BookDto dto = new BookDto();
        dto.setId(1L);
        dto.setAuthorId(1L);

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.adminUpdateBook(dto));
    }

    // =================================
    // ADMIN DELETE
    // =================================

//    @Test
//    void shouldDeleteBook() {
//
//        when(bookRepository.existsById(1L))
//                .thenReturn(true);
//
//        service.adminDeleteBook(1L);
//
//        verify(bookRepository).deleteById(1L);
//    }
//
//    @Test
//    void shouldThrowWhenDeletingMissingBook() {
//
//        when(bookRepository.existsById(1L))
//                .thenReturn(false);
//
//        assertThrows(RuntimeException.class, () ->
//                service.adminDeleteBook(1L));
//    }
}
