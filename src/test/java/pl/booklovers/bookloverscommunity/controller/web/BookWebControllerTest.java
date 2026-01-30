package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.*;
import pl.booklovers.bookloverscommunity.service.*;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private BookService bookService;
    @MockBean private ReviewService reviewService;
    @MockBean private UserService userService;
    @MockBean private BookshelfService bookshelfService;
    @MockBean private UserBookService userBookService;

    // helper
    private BookDto createBook() {
        BookDto dto = new BookDto();
        dto.setId(1L);
        dto.setTitle("Test Book");
        return dto;
    }

    private RatingDistributionRow rating() {
        return new RatingDistributionRow(5, 10L);
    }

    private BookshelfDto shelf() {
        BookshelfDto dto = new BookshelfDto();
        dto.setId(1L);
        dto.setUserId(1L);
        dto.setName("Test");
        return dto;
    }

    // ⭐ DETAILS (zalogowany user)
    @Test
    void shouldReturnBookDetails() throws Exception {

        when(userService.getCurrentUserIdOrNull()).thenReturn(1L);
        when(bookService.getBookById(1L)).thenReturn(createBook());
        when(reviewService.getReviewsForBook(1L)).thenReturn(List.of());
        when(reviewService.getAverageRating(1L)).thenReturn(4.5);
        when(reviewService.getReviewCount(1L)).thenReturn(5L);
        when(reviewService.getUserReviewForBook(1L, 1L)).thenReturn(null);
        when(bookshelfService.getUserShelves(1L)).thenReturn(List.of());
        when(userBookService.getReadersCount(1L)).thenReturn(12);
        when(reviewService.getRatingDistribution(1L))
                .thenReturn(List.of(rating()));

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/details"))
                .andExpect(model().attributeExists("book"))
                .andExpect(model().attributeExists("reviews"))
                .andExpect(model().attributeExists("readersCount"));

        verify(bookService).getBookById(1L);
    }

    // ⭐ DETAILS — niezalogowany
    @Test
    void shouldReturnBookDetailsForAnonymous() throws Exception {

        when(userService.getCurrentUserIdOrNull()).thenReturn(null);
        when(bookService.getBookById(1L)).thenReturn(createBook());
        when(reviewService.getReviewsForBook(1L)).thenReturn(List.of());
        when(reviewService.getAverageRating(1L)).thenReturn(4.5);
        when(reviewService.getReviewCount(1L)).thenReturn(5L);
        when(userBookService.getReadersCount(1L)).thenReturn(12);
        when(reviewService.getRatingDistribution(1L))
                .thenReturn(List.of(rating()));

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/details"));
    }

    // ⭐ VIEW SHELF OK
    @Test
    void shouldReturnShelfView() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(bookshelfService.getShelfById(1L)).thenReturn(shelf());
        when(userBookService.getBooksOnShelf(1L, 1L)).thenReturn(List.of());
        when(bookshelfService.getUserShelves(1L)).thenReturn(List.of());

        mockMvc.perform(get("/shelves/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("bookshelves/view"))
                .andExpect(model().attributeExists("books"));
    }

    // ⭐ VIEW SHELF forbidden
    @Test
    void shouldRedirectWhenShelfNotOwned() throws Exception {

        BookshelfDto чужa = new BookshelfDto();
        чужa.setId(1L);
        чужa.setUserId(999L);

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(bookshelfService.getShelfById(1L)).thenReturn(чужa);

        mockMvc.perform(get("/shelves/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves?error=forbidden"));
    }

    // ⭐ LIST BOOKS
    @Test
    void shouldReturnBooksList() throws Exception {

        when(bookService.getAllBooksWithRatings())
                .thenReturn(List.of(createBook()));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"))
                .andExpect(model().attributeExists("books"))
                .andExpect(model().attribute("query", ""));
    }

    // ⭐ SEARCH
    @Test
    void shouldSearchBooks() throws Exception {

        when(bookService.searchBooksWithRatings("harry"))
                .thenReturn(List.of(createBook()));

        mockMvc.perform(get("/books/search")
                        .param("query", "harry"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"))
                .andExpect(model().attribute("query", "harry"));
    }
}
