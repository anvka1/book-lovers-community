package pl.booklovers.bookloverscommunity.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.entity.*;
import pl.booklovers.bookloverscommunity.mapper.UserBookMapper;
import pl.booklovers.bookloverscommunity.repository.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserBookService {

    private final UserBookRepository userBookRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookshelfRepository bookshelfRepository;
    private final BookshelfService bookshelfService;

    /**
     * Pobiera wszystkie książki użytkownika (bez podziału na półki).
     */
    public List<UserBookDto> getUserBooks(Long userId) {
        return userBookRepository.findAllByUserId(userId)
                .stream()
                .map(UserBookMapper::toDto)
                .toList();
    }

    /**
     * Pobiera książki tylko z jednej półki.
     */
    public List<UserBookDto> getBooksOnShelf(Long userId, Long shelfId) {
        return userBookRepository.findAllByUserIdAndBookshelfId(userId, shelfId)
                .stream()
                .map(UserBookMapper::toDto)
                .toList();
    }

    /**
     * Dodaje książkę na wybraną półkę.
     * - Można mieć wiele CUSTOM
     * - Tylko jedną SYSTEM
     */
    @Transactional
    public void addBookToShelf(Long userId, Long bookId, Long shelfId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        Bookshelf targetShelf = bookshelfRepository.findById(shelfId)
                .orElseThrow(() -> new IllegalArgumentException("Shelf not found"));

        boolean targetIsSystem = targetShelf.getType() == BookshelfType.SYSTEM;

        List<UserBook> existingEntries =
                userBookRepository.findAllByUserIdAndBookId(userId, bookId);

        boolean alreadyOnThisShelf = existingEntries.stream()
                .anyMatch(ub -> ub.getBookshelf().getId().equals(shelfId));

        if (alreadyOnThisShelf) {
            throw new IllegalStateException("Książka już jest na tej półce.");
        }

        if (targetIsSystem) {
            existingEntries.stream()
                    .filter(ub -> ub.getBookshelf().getType() == BookshelfType.SYSTEM)
                    .findFirst()
                    .ifPresent(ub -> {
                        throw new IllegalStateException(
                                "Książka jest już na systemowej półce: "
                                        + ub.getBookshelf().getName()
                        );
                    });
        }

        UserBook entry = new UserBook(user, book, targetShelf);

        if (bookshelfService.isReadShelf(targetShelf)) {
            Integer readCount = user.getBooksReadThisYear();
            if (readCount == null) {
                readCount = 0;
            }
            user.setBooksReadThisYear(readCount + 1);
            userRepository.save(user);
        }

        userBookRepository.save(entry);
    }

    /**
     * Przenosi istniejący wpis między półkami.
     */
    @Transactional
    public void moveBook(Long userId, Long userBookId, Long targetShelfId) {

        UserBook ub = userBookRepository.findById(userBookId)
                .orElseThrow(() -> new IllegalArgumentException("UserBook not found"));

        if (!ub.getUser().getId().equals(userId)) {
            throw new SecurityException("Cannot move another user's book");
        }

        Bookshelf previous = ub.getBookshelf();
        Bookshelf target = bookshelfRepository.findById(targetShelfId)
                .orElseThrow(() -> new IllegalArgumentException("Target shelf not found"));

        User user = ub.getUser();

        if (!bookshelfService.isReadShelf(previous)
                && bookshelfService.isReadShelf(target)) {

            user.setBooksReadThisYear(user.getBooksReadThisYear() + 1);

        } else if (bookshelfService.isReadShelf(previous)
                && !bookshelfService.isReadShelf(target)) {

            user.setBooksReadThisYear(
                    Math.max(0, user.getBooksReadThisYear() - 1)
            );
        }

        ub.setBookshelf(target);
        userRepository.save(user);
        userBookRepository.save(ub);
    }

    /**
     * Usuwa książkę z półki.
     */
    @Transactional
    public void removeBook(Long userId, Long userBookId) {

        UserBook ub = userBookRepository.findById(userBookId)
                .orElseThrow(() -> new IllegalArgumentException("UserBook not found"));

        if (!ub.getUser().getId().equals(userId)) {
            throw new SecurityException("Cannot delete another user's book");
        }

        User user = ub.getUser();

        if (bookshelfService.isReadShelf(ub.getBookshelf())) {
            Integer count = user.getBooksReadThisYear();
            if (count == null) {
                count = 0;
            }
            user.setBooksReadThisYear(Math.max(0, count - 1));
            userRepository.save(user);
        }

        userBookRepository.delete(ub);
    }

    public int getReadersCount(Long bookId) {
        return userBookRepository.countReadersForBook(bookId);
    }
}
