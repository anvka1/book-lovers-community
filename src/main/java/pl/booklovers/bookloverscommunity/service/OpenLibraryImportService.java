package pl.booklovers.bookloverscommunity.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import pl.booklovers.bookloverscommunity.dto.OpenLibraryResponse;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.BookCategory;
import pl.booklovers.bookloverscommunity.repository.AuthorRepository;
import pl.booklovers.bookloverscommunity.repository.BookRepository;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OpenLibraryImportService {

    private final RestTemplate restTemplate;
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Transactional
    public int importBooks(String query) {

        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String url = "https://openlibrary.org/search.json?q=" + encodedQuery;

        OpenLibraryResponse response =
                restTemplate.getForObject(url, OpenLibraryResponse.class);

        if (response == null || response.getDocs() == null) {
            System.out.println("Brak danych z API");
            return 0;
        }

        int importedCount = 0;

        var docs = response.getDocs()
                .stream()
                .limit(20) // większy limit = większa szansa na sensowne rekordy
                .toList();

        for (var doc : docs) {

            // ✅ tytuł wymagany
            if (doc.getTitle() == null || doc.getTitle().isBlank()) {
                continue;
            }

            // ✅ autor wymagany
            if (doc.getAuthor_name() == null || doc.getAuthor_name().isEmpty()) {
                continue;
            }

            String authorName = doc.getAuthor_name().get(0);

            Author author = authorRepository
                    .findByNameIgnoreCase(authorName)
                    .orElseGet(() -> {
                        Author a = new Author();
                        a.setName(authorName);
                        return authorRepository.save(a);
                    });


            // ✅ ISBN opcjonalny
            String isbn = null;

            if (doc.getIsbn() != null && !doc.getIsbn().isEmpty()) {

                isbn = doc.getIsbn()
                        .stream()
                        .filter(i -> i != null && !i.isBlank())
                        .findFirst()
                        .orElse(null);

                // jeśli ISBN istnieje → pilnujemy unikalności
                if (isbn != null && bookRepository.existsByIsbn(isbn)) {
                    continue;
                }
            }

            Book book = new Book();
            book.setTitle(doc.getTitle());
            book.setAuthor(author);
            book.setPublicationYear(doc.getFirst_publish_year());
            book.setIsbn(isbn); // może być null ✔
            book.setCategory(BookCategory.INNE);

            bookRepository.save(book);
            importedCount++;
        }

        System.out.println("Zaimportowano książek: " + importedCount);

        return importedCount;
    }

    @Scheduled(cron = "0 30 3 * * *")
    @Profile("!test")
// codziennie o 03:30
    public void smartAutoImport() {

        long booksInDb = bookRepository.count();

        // 🔥 zabezpieczenie — nie rób ogromnej bazy
        if (booksInDb > 500) {
            System.out.println("AUTOIMPORT STOP — baza ma już " + booksInDb + " książek.");
            return;
        }

        List<String> queries = List.of(
                "bestseller",
                "fantasy",
                "science fiction",
                "popular books",
                "award winning novels"
        );

        String query = queries.get(new Random().nextInt(queries.size()));

        System.out.println("SMART AUTOIMPORT START -> " + query);

        int imported = importBooks(query);

        System.out.println("SMART AUTOIMPORT DONE -> dodano: " + imported);
    }




}
