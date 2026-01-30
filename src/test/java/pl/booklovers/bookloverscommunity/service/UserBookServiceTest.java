package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.booklovers.bookloverscommunity.entity.*;
import pl.booklovers.bookloverscommunity.repository.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserBookServiceTest {

    @Mock private UserBookRepository userBookRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookRepository bookRepository;
    @Mock private BookshelfRepository bookshelfRepository;
    @Mock private BookshelfService bookshelfService;

    @InjectMocks
    private UserBookService service;

    // 🔥 helper
    private User user(Long id) {
        User u = new User();
        u.setId(id);
        u.setBooksReadThisYear(0);
        return u;
    }

    private Book book(Long id) {
        Book b = new Book();
        b.setId(id);
        return b;
    }

    private Bookshelf shelf(Long id, BookshelfType type) {
        Bookshelf s = new Bookshelf();
        s.setId(id);
        s.setType(type);
        s.setName("Shelf");
        return s;
    }

    private UserBook entry(User u, Book b, Bookshelf s) {
        return new UserBook(u, b, s);
    }

    // =========================================
    // ADD BOOK
    // =========================================

    @Test
    void shouldAddBookToShelf() {

        User user = user(1L);
        Book book = book(2L);
        Bookshelf shelf = shelf(3L, BookshelfType.CUSTOM);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(bookshelfRepository.findById(3L)).thenReturn(Optional.of(shelf));
        when(userBookRepository.findAllByUserIdAndBookId(1L, 2L))
                .thenReturn(List.of());

        service.addBookToShelf(1L, 2L, 3L);

        verify(userBookRepository).save(any(UserBook.class));
    }

    @Test
    void shouldThrowWhenBookAlreadyOnShelf() {

        User user = user(1L);
        Book book = book(2L);
        Bookshelf shelf = shelf(3L, BookshelfType.CUSTOM);

        UserBook existing = entry(user, book, shelf);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(bookshelfRepository.findById(3L)).thenReturn(Optional.of(shelf));
        when(userBookRepository.findAllByUserIdAndBookId(1L, 2L))
                .thenReturn(List.of(existing));

        assertThrows(IllegalStateException.class, () ->
                service.addBookToShelf(1L, 2L, 3L));
    }

    @Test
    void shouldThrowWhenSystemShelfAlreadyUsed() {

        User user = user(1L);
        Book book = book(2L);

        Bookshelf system1 = shelf(3L, BookshelfType.SYSTEM);
        Bookshelf system2 = shelf(4L, BookshelfType.SYSTEM);

        UserBook existing = entry(user, book, system1);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(bookshelfRepository.findById(4L)).thenReturn(Optional.of(system2));
        when(userBookRepository.findAllByUserIdAndBookId(1L, 2L))
                .thenReturn(List.of(existing));

        assertThrows(IllegalStateException.class, () ->
                service.addBookToShelf(1L, 2L, 4L));
    }

    @Test
    void shouldIncreaseReadCountWhenAddingToReadShelf() {

        User user = user(1L);
        Book book = book(2L);
        Bookshelf readShelf = shelf(3L, BookshelfType.SYSTEM);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(book));
        when(bookshelfRepository.findById(3L)).thenReturn(Optional.of(readShelf));
        when(userBookRepository.findAllByUserIdAndBookId(1L, 2L))
                .thenReturn(List.of());
        when(bookshelfService.isReadShelf(readShelf)).thenReturn(true);

        service.addBookToShelf(1L, 2L, 3L);

        assertEquals(1, user.getBooksReadThisYear());
        verify(userRepository).save(user);
    }

    // =========================================
    // MOVE BOOK
    // =========================================

    @Test
    void shouldMoveBookAndIncreaseReadCount() {

        User user = user(1L);
        user.setBooksReadThisYear(0);

        Bookshelf prev = shelf(1L, BookshelfType.CUSTOM);
        Bookshelf target = shelf(2L, BookshelfType.SYSTEM);

        UserBook ub = entry(user, book(10L), prev);
        ub.setId(5L);

        when(userBookRepository.findById(5L)).thenReturn(Optional.of(ub));
        when(bookshelfRepository.findById(2L)).thenReturn(Optional.of(target));

        when(bookshelfService.isReadShelf(prev)).thenReturn(false);
        when(bookshelfService.isReadShelf(target)).thenReturn(true);

        service.moveBook(1L, 5L, 2L);

        assertEquals(1, user.getBooksReadThisYear());
        verify(userRepository).save(user);
        verify(userBookRepository).save(ub);
    }

    @Test
    void shouldDecreaseReadCountWhenMovingOutOfReadShelf() {

        User user = user(1L);
        user.setBooksReadThisYear(5);

        Bookshelf prev = shelf(1L, BookshelfType.SYSTEM);
        Bookshelf target = shelf(2L, BookshelfType.CUSTOM);

        UserBook ub = entry(user, book(10L), prev);

        when(userBookRepository.findById(any())).thenReturn(Optional.of(ub));
        when(bookshelfRepository.findById(2L)).thenReturn(Optional.of(target));

        when(bookshelfService.isReadShelf(prev)).thenReturn(true);
        when(bookshelfService.isReadShelf(target)).thenReturn(false);

        service.moveBook(1L, ub.getId(), 2L);

        assertEquals(4, user.getBooksReadThisYear());
    }

    @Test
    void shouldThrowWhenMovingOtherUsersBook() {

        User owner = user(99L);
        UserBook ub = entry(owner, book(1L), shelf(1L, BookshelfType.CUSTOM));

        when(userBookRepository.findById(any()))
                .thenReturn(Optional.of(ub));

        assertThrows(SecurityException.class, () ->
                service.moveBook(1L, 1L, 2L));
    }

    // =========================================
    // REMOVE BOOK
    // =========================================

    @Test
    void shouldRemoveBook() {

        User user = user(1L);
        Bookshelf shelf = shelf(1L, BookshelfType.CUSTOM);
        UserBook ub = entry(user, book(1L), shelf);

        when(userBookRepository.findById(any()))
                .thenReturn(Optional.of(ub));

        when(bookshelfService.isReadShelf(shelf))
                .thenReturn(false);

        service.removeBook(1L, 1L);

        verify(userBookRepository).delete(ub);
    }

    @Test
    void shouldDecreaseReadCountWhenRemovingFromReadShelf() {

        User user = user(1L);
        user.setBooksReadThisYear(3);

        Bookshelf read = shelf(1L, BookshelfType.SYSTEM);
        UserBook ub = entry(user, book(1L), read);

        when(userBookRepository.findById(any()))
                .thenReturn(Optional.of(ub));

        when(bookshelfService.isReadShelf(read))
                .thenReturn(true);

        service.removeBook(1L, 1L);

        assertEquals(2, user.getBooksReadThisYear());
    }

    @Test
    void shouldThrowWhenDeletingOtherUsersBook() {

        User owner = user(5L);
        UserBook ub = entry(owner, book(1L), shelf(1L, BookshelfType.CUSTOM));

        when(userBookRepository.findById(any()))
                .thenReturn(Optional.of(ub));

        assertThrows(SecurityException.class, () ->
                service.removeBook(1L, 1L));
    }

    // =========================================
    // READERS COUNT
    // =========================================

    @Test
    void shouldReturnReadersCount() {

        when(userBookRepository.countReadersForBook(10L))
                .thenReturn(7);

        int count = service.getReadersCount(10L);

        assertEquals(7, count);
    }
}
