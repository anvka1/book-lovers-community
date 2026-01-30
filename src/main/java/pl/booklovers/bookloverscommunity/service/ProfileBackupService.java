package pl.booklovers.bookloverscommunity.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.booklovers.bookloverscommunity.dto.ProfileBackupDto;
import pl.booklovers.bookloverscommunity.entity.*;
import pl.booklovers.bookloverscommunity.repository.*;

@Service
@RequiredArgsConstructor
public class ProfileBackupService {

    private final UserRepository userRepository;
    private final BookshelfRepository bookshelfRepository;
    private final UserBookRepository userBookRepository;
    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;

    // EXPORT
    public ProfileBackupDto generateBackup(Long userId) {
        ProfileBackupDto dto = new ProfileBackupDto();

        var shelves = bookshelfRepository.findAllByUserId(userId)
                .stream()
                .map(s -> {
                    var entry = new ProfileBackupDto.ShelfEntry();
                    entry.setName(s.getName());
                    entry.setType(s.getType().name());

                    var bookIds = userBookRepository
                            .findAllByUserIdAndBookshelfId(userId, s.getId())
                            .stream()
                            .map(ub -> ub.getBook().getId())
                            .toList();

                    entry.setBooks(bookIds);
                    return entry;
                })
                .toList();

        dto.setShelves(shelves);

        var reviews = reviewRepository.findAllByUserId(userId)
                .stream()
                .map(r -> {
                    var e = new ProfileBackupDto.ReviewEntry();
                    e.setBookId(r.getBook().getId());
                    e.setRating(r.getRating());
                    e.setComment(r.getComment());
                    return e;
                })
                .toList();

        dto.setReviews(reviews);

        return dto;
    }

    // IMPORT
    @Transactional
    public void importBackup(Long userId, MultipartFile file) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        ProfileBackupDto backup = mapper.readValue(file.getInputStream(), ProfileBackupDto.class);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        for (var shelfDto : backup.getShelves()) {

            Bookshelf shelf = bookshelfRepository.findByUserIdAndName(userId, shelfDto.getName())
                    .orElseGet(() -> {
                        Bookshelf s = new Bookshelf();
                        s.setName(shelfDto.getName());
                        s.setUser(user);
                        s.setType(BookshelfType.valueOf(shelfDto.getType()));
                        return bookshelfRepository.save(s);
                    });

            for (Long bookId : shelfDto.getBooks()) {
                bookRepository.findById(bookId).ifPresent(book -> {

                    boolean exists = userBookRepository.existsByUserIdAndBookId(userId, bookId);

                    if (!exists) {
                        UserBook ub = new UserBook();
                        ub.setUser(user);
                        ub.setBook(book);
                        ub.setBookshelf(shelf);
                        userBookRepository.save(ub);
                    }
                });
            }
        }

        for (var r : backup.getReviews()) {

            var book = bookRepository.findById(r.getBookId());
            if (book.isEmpty()) continue;

            var existing = reviewRepository.findByUserIdAndBookId(userId, r.getBookId());

            if (existing.isEmpty()) {
                Review review = new Review();
                review.setUser(user);
                review.setBook(book.get());
                review.setRating(r.getRating());
                review.setComment(r.getComment());
                reviewRepository.save(review);
            }
        }
    }
}
