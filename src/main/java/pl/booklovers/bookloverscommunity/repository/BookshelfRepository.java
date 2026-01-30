package pl.booklovers.bookloverscommunity.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.booklovers.bookloverscommunity.entity.Bookshelf;

import java.util.List;
import java.util.Optional;

public interface BookshelfRepository extends JpaRepository<Bookshelf, Long> {

    List<Bookshelf> findAllByUserId(Long userId);

    boolean existsByUserIdAndName(Long userId, String name);

    Optional<Bookshelf> findByUserIdAndName(Long userId, String name);

    @Transactional
    void deleteByUserId(Long userId);


    @Modifying
    @Query("DELETE FROM Bookshelf s WHERE s.user.id = :userId AND s.type = 'CUSTOM'")
    void deleteAllCustomByUserId(@Param("userId") Long userId);
}
