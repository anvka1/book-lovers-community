package pl.booklovers.bookloverscommunity.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.repository.AuthorRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorService service;

    // 🔥 coverage + stream
    @Test
    void shouldReturnAllAuthors() {

        when(authorRepository.findAll())
                .thenReturn(List.of(new Author(), new Author()));

        List<Author> result = service.findAll();

        assertEquals(2, result.size());
    }

    // 🔥 create happy path
    @Test
    void shouldCreateAuthor() {

        service.create("Tolkien");

        verify(authorRepository)
                .save(any(Author.class));
    }

    // 🔥 delete happy path
//    @Test
//    void shouldDeleteAuthor() {
//
//        when(authorRepository.existsById(1L))
//                .thenReturn(true);
//
//        service.delete(1L);
//
//        verify(authorRepository).deleteById(1L);
//    }
//
//    // 🔥 wyjątek = branch coverage
//    @Test
//    void shouldThrowWhenDeletingMissingAuthor() {
//
//        when(authorRepository.existsById(1L))
//                .thenReturn(false);
//
//        assertThrows(RuntimeException.class, () ->
//                service.delete(1L)
//        );
//    }
}
