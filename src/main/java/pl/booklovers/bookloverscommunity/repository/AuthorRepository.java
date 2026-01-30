package pl.booklovers.bookloverscommunity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.booklovers.bookloverscommunity.entity.Author;

import java.util.Optional;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByName(String name);
    boolean existsByName(String name);
    Optional<Author> findByNameIgnoreCase(String name);

}
