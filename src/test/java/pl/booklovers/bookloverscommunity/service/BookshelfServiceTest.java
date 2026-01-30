package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import pl.booklovers.bookloverscommunity.entity.*;
import pl.booklovers.bookloverscommunity.repository.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BookshelfServiceTest {

    @Mock private BookshelfRepository bookshelfRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private BookshelfService service;

    // helper
    private User user(Long id) {
        User u = new User();
        u.setId(id);
        return u;
    }

    private Bookshelf customShelf(User user) {
        Bookshelf s = new Bookshelf();
        s.setId(10L);
        s.setName("Fantasy");
        s.setType(BookshelfType.CUSTOM);
        s.setUser(user);
        return s;
    }

    private Bookshelf systemShelf(User user) {
        Bookshelf s = new Bookshelf();
        s.setId(20L);
        s.setName("Przeczytane");
        s.setType(BookshelfType.SYSTEM);
        s.setUser(user);
        return s;
    }

    // =================================
    // GET USER SHELVES
    // =================================

    @Test
    void shouldReturnUserShelves() {

        User user = user(1L);
        Bookshelf shelf = customShelf(user);

        when(bookshelfRepository.findAllByUserId(1L))
                .thenReturn(List.of(shelf));

        var result = service.getUserShelves(1L);

        assertEquals(1, result.size());
        assertEquals("Fantasy", result.get(0).getName());
    }

    // =================================
    // CREATE SHELF
    // =================================

    @Test
    void shouldCreateShelf() {

        User user = user(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookshelfRepository.existsByUserIdAndName(1L, "Fantasy"))
                .thenReturn(false);

        service.createShelf(1L, "Fantasy");

        verify(bookshelfRepository).save(any(Bookshelf.class));
    }

    @Test
    void shouldThrowWhenUserNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.createShelf(1L, "Fantasy"));
    }

    @Test
    void shouldThrowWhenShelfAlreadyExists() {

        User user = user(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(bookshelfRepository.existsByUserIdAndName(1L, "Fantasy"))
                .thenReturn(true);

        assertThrows(IllegalStateException.class, () ->
                service.createShelf(1L, "Fantasy"));
    }

    // =================================
    // DELETE
    // =================================

    @Test
    void shouldDeleteCustomShelf() {

        Bookshelf shelf = customShelf(user(1L));

        when(bookshelfRepository.findById(5L))
                .thenReturn(Optional.of(shelf));

        service.deleteShelf(5L);

        verify(bookshelfRepository).delete(shelf);
    }

    @Test
    void shouldThrowWhenDeletingSystemShelf() {

        Bookshelf shelf = systemShelf(user(1L));

        when(bookshelfRepository.findById(5L))
                .thenReturn(Optional.of(shelf));

        assertThrows(IllegalStateException.class, () ->
                service.deleteShelf(5L));
    }

    @Test
    void shouldThrowWhenShelfNotFound() {

        when(bookshelfRepository.findById(5L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.deleteShelf(5L));
    }

    // =================================
    // SYSTEM SHELVES
    // =================================

    @Test
    void shouldCreateSystemShelvesIfMissing() {

        User user = user(1L);

        when(bookshelfRepository.existsByUserIdAndName(any(), any()))
                .thenReturn(false);

        service.createSystemShelvesForUser(user);

        verify(bookshelfRepository, times(3))
                .save(any(Bookshelf.class));
    }

    @Test
    void shouldNotCreateSystemShelvesWhenAlreadyExist() {

        User user = user(1L);

        when(bookshelfRepository.existsByUserIdAndName(any(), any()))
                .thenReturn(true);

        service.createSystemShelvesForUser(user);

        verify(bookshelfRepository, never())
                .save(any());
    }

    // =================================
    // GET BY ID
    // =================================

    @Test
    void shouldReturnShelfDto() {

        User user = user(1L);
        Bookshelf shelf = customShelf(user);

        when(bookshelfRepository.findById(10L))
                .thenReturn(Optional.of(shelf));

        var dto = service.getShelfById(10L);

        assertEquals("Fantasy", dto.getName());
        assertEquals("CUSTOM", dto.getType());
        assertEquals(1L, dto.getUserId());
    }

    @Test
    void shouldThrowWhenShelfDtoNotFound() {

        when(bookshelfRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
                service.getShelfById(10L));
    }

    // =================================
    // READ SHELF
    // =================================

    @Test
    void shouldRecognizeReadShelf() {

        Bookshelf shelf = new Bookshelf();
        shelf.setName("Przeczytane");

        assertTrue(service.isReadShelf(shelf));
    }

    @Test
    void shouldReturnFalseForNonReadShelf() {

        Bookshelf shelf = new Bookshelf();
        shelf.setName("Wishlist");

        assertFalse(service.isReadShelf(shelf));
    }

    @Test
    void shouldReturnFalseForNullShelf() {
        assertFalse(service.isReadShelf(null));
    }
}
