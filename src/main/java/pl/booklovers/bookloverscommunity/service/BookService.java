package pl.booklovers.bookloverscommunity.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.mapper.BookMapper;
import pl.booklovers.bookloverscommunity.repository.AuthorRepository;
import pl.booklovers.bookloverscommunity.repository.BookRepository;
import pl.booklovers.bookloverscommunity.repository.ReviewRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;
    private final AuthorRepository authorRepository;

    public List<BookDto> getAllBooksWithRatings() {
        return bookRepository.findAll()
                .stream()
                .map(book -> {
                    BookDto dto = BookMapper.toDto(book);

                    dto.setAuthorName(book.getAuthor().getName());
                    dto.setAuthorId(book.getAuthor().getId());

                    Double avg = reviewRepository.getAverageRating(book.getId());
                    Long count = reviewRepository.getReviewCount(book.getId());

                    dto.setAvgRating(avg != null ? avg : 0.0);
                    dto.setReviewCount(count != null ? count : 0L);

                    return dto;
                })
                .toList();
    }



    public List<BookDto> searchBooksWithRatings(String query) {
        return bookRepository.search(query)
                .stream()
                .map(book -> {
                    BookDto dto = BookMapper.toDto(book);

                    dto.setAuthorName(book.getAuthor().getName());
                    dto.setAuthorId(book.getAuthor().getId());

                    Double avg = reviewRepository.getAverageRating(book.getId());
                    Long count = reviewRepository.getReviewCount(book.getId());

                    dto.setAvgRating(avg != null ? avg : 0.0);
                    dto.setReviewCount(count != null ? count : 0L);

                    return dto;
                })
                .toList();
    }



    public BookDto getBookById(Long id) {
        return bookRepository.findById(id)
                .map(book -> {
                    BookDto dto = BookMapper.toDto(book);

                    dto.setAuthorName(book.getAuthor().getName());
                    dto.setAuthorId(book.getAuthor().getId());

                    Double avg = reviewRepository.getAverageRating(id);
                    Long count = reviewRepository.getReviewCount(id);
                    dto.setAvgRating(avg != null ? avg : 0.0);
                    dto.setReviewCount(count != null ? count : 0L);

                    return dto;
                })
                .orElseThrow(() -> new RuntimeException("Book not found"));
    }



    public List<BookDto> findPopularBooks() {
        List<Object[]> rows = reviewRepository.findMostReviewedBooks();

        return rows.stream()
                .limit(3)
                .map(row -> {
                    Long bookId = (Long) row[0];
                    Long count = (Long) row[1];

                    BookDto dto = getBookById(bookId);

                    Double avg = reviewRepository.getAverageRating(bookId);
                    dto.setAvgRating(avg != null ? avg : 0.0);
                    dto.setReviewCount(count != null ? count : 0L);

                    return dto;
                })
                .toList();
    }




    public List<BookDto> findTopRatedBooks() {
        List<Object[]> rows = reviewRepository.findBestRatedBooks();

        return rows.stream()
                .limit(3)
                .map(row -> {
                    Long bookId = (Long) row[0];
                    Double avg = ((Number) row[1]).doubleValue();

                    BookDto dto = getBookById(bookId);
                    Long count = reviewRepository.getReviewCount(bookId);

                    dto.setAvgRating(avg != null ? avg : 0.0);
                    dto.setReviewCount(count != null ? count : 0L);

                    return dto;
                })
                .toList();
    }


// =====================
// CRUD dla ADMINA
// =====================

    public List<BookDto> adminGetAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(book -> {
                    var dto = BookMapper.toDto(book);
                    dto.setAuthorName(book.getAuthor().getName());
                    dto.setAuthorId(book.getAuthor().getId());
                    return dto;
                })
                .toList();
    }

    @Transactional
    public void adminCreateBook(BookDto dto) {
        Author author = authorRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new RuntimeException("Author not found"));

        var book = BookMapper.toEntity(dto, author);
        bookRepository.save(book);
    }


    @Transactional
    public void adminUpdateBook(BookDto dto) {
        var book = bookRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Author author = authorRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new RuntimeException("Author not found"));

        BookMapper.updateEntity(book, dto, author);
        bookRepository.save(book);
    }

    @Transactional
    public void adminDeleteBook(Long id) {

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        bookRepository.delete(book);
    }




}
