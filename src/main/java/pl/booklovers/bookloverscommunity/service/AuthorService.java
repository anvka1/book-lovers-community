package pl.booklovers.bookloverscommunity.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.exception.BusinessException;
import pl.booklovers.bookloverscommunity.repository.AuthorRepository;
import pl.booklovers.bookloverscommunity.repository.BookRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    public List<Author> findAll() {
        return authorRepository.findAll();
    }

    @Transactional
    public void create(String name) {
        Author a = new Author();
        a.setName(name);
        authorRepository.save(a);
    }

    @Transactional
    public void delete(Long id) {

        if(bookRepository.existsByAuthorId(id)){
            throw new BusinessException(
                    "Nie można usunąć autora — ma przypisane książki."
            );
        }

        authorRepository.deleteById(id);
    }


}
