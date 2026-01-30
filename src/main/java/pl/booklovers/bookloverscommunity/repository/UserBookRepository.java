package pl.booklovers.bookloverscommunity.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.booklovers.bookloverscommunity.entity.UserBook;

import java.util.List;
import java.util.Optional;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {

    List<UserBook> findAllByUserId(Long userId);

    //Optional<UserBook> findByUserIdAndBookId(Long userId, Long bookId);
    List<UserBook> findAllByUserIdAndBookId(Long userId, Long bookId);

    List<UserBook> findAllByUserIdAndBookshelfId(Long userId, Long bookshelfId);

    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    @Modifying
    @Query("DELETE FROM UserBook ub WHERE ub.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

    @Query("""
    SELECT COUNT(DISTINCT ub.user.id)
    FROM UserBook ub
    WHERE ub.book.id = :bookId
      AND LOWER(ub.bookshelf.name) = 'przeczytane'
""")
    int countReadersForBook(@Param("bookId") Long bookId);

    @Transactional
    void deleteByUserId(Long userId);



}
