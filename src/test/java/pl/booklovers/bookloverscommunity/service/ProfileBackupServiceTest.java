package pl.booklovers.bookloverscommunity.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockMultipartFile;

import pl.booklovers.bookloverscommunity.dto.ProfileBackupDto;
import pl.booklovers.bookloverscommunity.entity.*;
import pl.booklovers.bookloverscommunity.repository.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileBackupServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private BookshelfRepository bookshelfRepository;
    @Mock private UserBookRepository userBookRepository;
    @Mock private ReviewRepository reviewRepository;
    @Mock private BookRepository bookRepository;

    @InjectMocks
    private ProfileBackupService service;

    // helper
    private User user(Long id) {
        User u = new User();
        u.setId(id);
        return u;
    }

    private Book book(Long id) {
        Book b = new Book();
        b.setId(id);
        return b;
    }

    private Bookshelf shelf(Long id) {
        Bookshelf s = new Bookshelf();
        s.setId(id);
        s.setName("Shelf");
        s.setType(BookshelfType.CUSTOM);
        return s;
    }

    // =================================
    // EXPORT
    // =================================

    @Test
    void shouldGenerateBackup() {

        Bookshelf shelf = shelf(1L);
        UserBook ub = new UserBook();
        ub.setBook(book(10L));

        Review review = new Review();
        review.setBook(book(20L));
        review.setRating(5);
        review.setComment("great");

        when(bookshelfRepository.findAllByUserId(1L))
                .thenReturn(List.of(shelf));

        when(userBookRepository.findAllByUserIdAndBookshelfId(1L, 1L))
                .thenReturn(List.of(ub));

        when(reviewRepository.findAllByUserId(1L))
                .thenReturn(List.of(review));

        ProfileBackupDto dto = service.generateBackup(1L);

        assertEquals(1, dto.getShelves().size());
        assertEquals(1, dto.getReviews().size());
    }

    // =================================
    // IMPORT
    // =================================

    @Test
    void shouldImportBackup() throws Exception {

        String json = """
        {
          "shelves":[
            {"name":"MyShelf","type":"CUSTOM","books":[1]}
          ],
          "reviews":[
            {"bookId":1,"rating":5,"comment":"great"}
          ]
        }
        """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                json.getBytes()
        );

        User user = user(1L);
        Bookshelf shelf = shelf(2L);
        Book book = book(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookshelfRepository.findByUserIdAndName(1L, "MyShelf"))
                .thenReturn(Optional.of(shelf));

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(userBookRepository.existsByUserIdAndBookId(1L, 1L))
                .thenReturn(false);

        when(reviewRepository.findByUserIdAndBookId(1L, 1L))
                .thenReturn(Optional.empty());

        service.importBackup(1L, file);

        verify(userBookRepository).save(any(UserBook.class));
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void shouldCreateShelfWhenMissing() throws Exception {

        String json = """
        {
          "shelves":[
            {"name":"NewShelf","type":"CUSTOM","books":[]}
          ],
          "reviews":[]
        }
        """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                json.getBytes()
        );

        User user = user(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookshelfRepository.findByUserIdAndName(1L, "NewShelf"))
                .thenReturn(Optional.empty());

        when(bookshelfRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        service.importBackup(1L, file);

        verify(bookshelfRepository).save(any(Bookshelf.class));
    }

    @Test
    void shouldSkipWhenBookDoesNotExist() throws Exception {

        String json = """
        {
          "shelves":[
            {"name":"Shelf","type":"CUSTOM","books":[99]}
          ],
          "reviews":[]
        }
        """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                json.getBytes()
        );

        User user = user(1L);
        Bookshelf shelf = shelf(2L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookshelfRepository.findByUserIdAndName(any(), any()))
                .thenReturn(Optional.of(shelf));

        when(bookRepository.findById(99L))
                .thenReturn(Optional.empty());

        service.importBackup(1L, file);

        verify(userBookRepository, never())
                .save(any());
    }

    @Test
    void shouldNotDuplicateUserBook() throws Exception {

        String json = """
        {
          "shelves":[
            {"name":"Shelf","type":"CUSTOM","books":[1]}
          ],
          "reviews":[]
        }
        """;

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                json.getBytes()
        );

        User user = user(1L);
        Bookshelf shelf = shelf(2L);
        Book book = book(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookshelfRepository.findByUserIdAndName(any(), any()))
                .thenReturn(Optional.of(shelf));

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(userBookRepository.existsByUserIdAndBookId(1L, 1L))
                .thenReturn(true);

        service.importBackup(1L, file);

        verify(userBookRepository, never())
                .save(any());
    }

    @Test
    void shouldThrowWhenUserMissing() throws Exception {

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "backup.json",
                "application/json",
                "{}".getBytes()
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                service.importBackup(1L, file));
    }
}
