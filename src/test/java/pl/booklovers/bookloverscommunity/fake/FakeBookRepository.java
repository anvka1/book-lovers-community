package pl.booklovers.bookloverscommunity.fake;

import pl.booklovers.bookloverscommunity.repository.BookRepository;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

public class FakeBookRepository {

    private final Map<Long, Boolean> storage = new HashMap<>();

    public BookRepository create() {

        BookRepository repo = mock(BookRepository.class);

        when(repo.existsById(anyLong()))
                .thenAnswer(invocation ->
                        storage.containsKey(invocation.getArgument(0)));

        doAnswer(invocation -> {
            storage.remove(invocation.getArgument(0));
            return null;
        }).when(repo).deleteById(anyLong());

        return repo;
    }

    public void add(Long id) {
        storage.put(id, true);
    }

    public boolean exists(Long id) {
        return storage.containsKey(id);
    }
}
