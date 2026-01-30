package pl.booklovers.bookloverscommunity.controller.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.dto.BookshelfDto;
import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;
import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.service.BookService;
import pl.booklovers.bookloverscommunity.service.ReviewService;
import pl.booklovers.bookloverscommunity.service.UserService;
import pl.booklovers.bookloverscommunity.service.BookshelfService;
import pl.booklovers.bookloverscommunity.service.UserBookService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping
public class BookWebController {

    private final BookService bookService;
    private final ReviewService reviewService;
    private final UserService userService;
    private final BookshelfService bookshelfService;
    private final UserBookService userBookService;

    /**
     * Szczegóły książki + recenzje + przycisk dodaj/edytuj recenzję.
     */
    @GetMapping("/books/{id}")
    public String details(@PathVariable Long id, Model model) {

        Long userId = userService.getCurrentUserIdOrNull();

        // pobranie 1 książki z oceną
        BookDto book = bookService.getBookById(id);
        model.addAttribute("book", book);

        // recenzje
        model.addAttribute("reviews", reviewService.getReviewsForBook(id));
        model.addAttribute("avgRating", reviewService.getAverageRating(id));
        model.addAttribute("reviewCount", reviewService.getReviewCount(id));

        if (userId != null) {
            model.addAttribute("userReview", reviewService.getUserReviewForBook(userId, id));
            model.addAttribute("shelves", bookshelfService.getUserShelves(userId));
        } else {
            model.addAttribute("userReview", null);
        }

        int readersCount = userBookService.getReadersCount(id);
        model.addAttribute("readersCount", readersCount);

        var ratingDistribution = reviewService.getRatingDistribution(id);
        model.addAttribute("ratingDistribution", ratingDistribution);

        long maxRatingCount = ratingDistribution.stream()
                .mapToLong(RatingDistributionRow::getCount)
                .max()
                .orElse(1L);

        model.addAttribute("maxRatingCount", maxRatingCount);


        return "books/details";
    }


    /**
     * Wyświetlanie książek znajdujących się na konkretnej półce.
     */
    @GetMapping("/shelves/{id}")
    public String viewShelf(@PathVariable Long id, Model model) {

        Long userId = userService.getCurrentUserId();

        BookshelfDto shelf = bookshelfService.getShelfById(id);

        if (!shelf.getUserId().equals(userId)) {
            return "redirect:/shelves?error=forbidden";
        }

        List<UserBookDto> books = userBookService.getBooksOnShelf(userId, id);

        model.addAttribute("shelf", shelf);
        model.addAttribute("books", books);

        // ⭐ WAŻNE — wszystkie półki do przenoszenia
        model.addAttribute("allShelves", bookshelfService.getUserShelves(userId));

        return "bookshelves/view";
    }


    /**
     * Lista wszystkich książek.
     */
    @GetMapping("/books")
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooksWithRatings());
        model.addAttribute("query", "");
        return "books/list";
    }

    /**
     * Wyszukiwanie książek
     */
    @GetMapping("/books/search")
    public String searchBooks(@RequestParam String query, Model model) {
        model.addAttribute("books", bookService.searchBooksWithRatings(query));
        model.addAttribute("query", query);
        return "books/list";
    }

}
