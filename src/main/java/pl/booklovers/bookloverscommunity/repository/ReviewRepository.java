package pl.booklovers.bookloverscommunity.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.booklovers.bookloverscommunity.entity.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("SELECT r FROM Review r WHERE r.book.id = :bookId ORDER BY r.id DESC")
    List<Review> findAllByBookId(Long bookId);

    @Query("SELECT r.rating AS rating, COUNT(r) AS count FROM Review r WHERE r.book.id = :bookId GROUP BY r.rating ORDER BY r.rating DESC")
    List<Object[]> getRatingDistribution(Long bookId);

    Optional<Review> findByUserIdAndBookId(Long userId, Long bookId);

    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.book.id = :bookId")
    Double getAverageRating(Long bookId);

    @Query("SELECT COUNT(r.id) FROM Review r WHERE r.book.id = :bookId")
    Long getReviewCount(Long bookId);

    @Query("SELECT r.book.id, COUNT(r.id) AS cnt FROM Review r GROUP BY r.book.id ORDER BY cnt DESC")
    List<Object[]> findMostReviewedBooks();

    @Query("SELECT r.book.id, AVG(r.rating) AS avg FROM Review r GROUP BY r.book.id ORDER BY avg DESC")
    List<Object[]> findBestRatedBooks();

    @Query("SELECT r FROM Review r JOIN FETCH r.user u JOIN FETCH r.book b")
    List<Review> findAllWithUserAndBook();


    List<Review> findAllByUserId(Long userId);

    @Transactional
    void deleteByUserId(Long userId);

    @Modifying
    @Query("DELETE FROM Review r WHERE r.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);

    @Query("""
    SELECT r.rating AS rating, COUNT(r) AS cnt
    FROM Review r
    WHERE r.book.id = :bookId
    GROUP BY r.rating
    ORDER BY r.rating DESC
""")
    List<Object[]> getRatingDistributionRaw(@Param("bookId") Long bookId);



}
