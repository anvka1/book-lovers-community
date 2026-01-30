package pl.booklovers.bookloverscommunity.service;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.booklovers.bookloverscommunity.dto.BookshelfDto;
import pl.booklovers.bookloverscommunity.entity.Bookshelf;
import pl.booklovers.bookloverscommunity.entity.BookshelfType;
import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.repository.BookshelfRepository;
import pl.booklovers.bookloverscommunity.repository.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookshelfService {

    private final BookshelfRepository bookshelfRepository;
    private final UserRepository userRepository;

    // ✔️ Pobieranie półek użytkownika
    public List<BookshelfDto> getUserShelves(Long userId) {
        return bookshelfRepository.findAllByUserId(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // ✔️ Tworzenie półki CUSTOM
    @Transactional
    public void createShelf(Long userId, String name) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (bookshelfRepository.existsByUserIdAndName(userId, name)) {
            throw new IllegalStateException("Shelf with this name already exists");
        }

        Bookshelf shelf = new Bookshelf();
        shelf.setName(name);
        shelf.setUser(user);
        shelf.setType(BookshelfType.CUSTOM);

        bookshelfRepository.save(shelf);
    }

    // ✔️ Usuwanie półek CUSTOM
    @Transactional
    public void deleteShelf(Long id) {
        Bookshelf shelf = bookshelfRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Shelf not found"));

        if (shelf.getType() == BookshelfType.SYSTEM) {
            throw new IllegalStateException("Cannot delete system shelf");
        }

        bookshelfRepository.delete(shelf);
    }

    // ✔️ Tworzenie półek SYSTEM
    @Transactional
    public void createSystemShelvesForUser(User user) {

        if (!bookshelfRepository.existsByUserIdAndName(user.getId(), "Chcę przeczytać")) {
            bookshelfRepository.save(new Bookshelf("Chcę przeczytać", BookshelfType.SYSTEM, user));
        }

        if (!bookshelfRepository.existsByUserIdAndName(user.getId(), "W trakcie czytania")) {
            bookshelfRepository.save(new Bookshelf("W trakcie czytania", BookshelfType.SYSTEM, user));
        }

        if (!bookshelfRepository.existsByUserIdAndName(user.getId(), "Przeczytane")) {
            bookshelfRepository.save(new Bookshelf("Przeczytane", BookshelfType.SYSTEM, user));
        }
    }

    private BookshelfDto toDto(Bookshelf shelf) {
        BookshelfDto dto = new BookshelfDto();
        dto.setId(shelf.getId());
        dto.setName(shelf.getName());
        dto.setType(shelf.getType().name());
        dto.setUserId(shelf.getUser().getId());
        return dto;
    }

    public BookshelfDto getShelfById(Long id) {
        return bookshelfRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new NoSuchElementException("Shelf not found"));
    }

    public boolean isReadShelf(Bookshelf shelf) {
        return shelf != null && "Przeczytane".equalsIgnoreCase(shelf.getName());
    }
}
