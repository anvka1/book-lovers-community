package pl.booklovers.bookloverscommunity.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.booklovers.bookloverscommunity.entity.Book;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
    SELECT DISTINCT b FROM Book b
    LEFT JOIN b.author a
    WHERE 
        LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
        OR (a.name IS NOT NULL AND LOWER(a.name) LIKE LOWER(CONCAT('%', :query, '%')))
        OR (b.isbn IS NOT NULL AND LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%')))
""")
    List<Book> search(String query);

    boolean existsByIsbn(String isbn);

    Page<Book> findAll(Pageable pageable);

    boolean existsByAuthorId(Long authorId);

}



//Repository to: „klasa, która umie gadać z bazą danych zamiast nas”
//Bez repository:
//tabele są
//ale aplikacja nie potrafi nic do nich zapisać
