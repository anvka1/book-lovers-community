package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.service.BookService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    // ✅ GET paginated
    @Test
    void shouldReturnPagedBooks() throws Exception {

        when(bookService.getAllBooksWithRatings())
                .thenReturn(List.of(new BookDto(), new BookDto()));

        mockMvc.perform(get("/api/v1/books?page=0&size=10"))
                .andExpect(status().isOk());

        verify(bookService).getAllBooksWithRatings();
    }

    // ✅ GET by id
    @Test
    void shouldReturnBookById() throws Exception {

        when(bookService.getBookById(1L))
                .thenReturn(new BookDto());

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk());

        verify(bookService).getBookById(1L);
    }

    // ✅ 404 when not found
    @Test
    void shouldReturn404WhenBookNotFound() throws Exception {

        when(bookService.getBookById(1L))
                .thenThrow(new RuntimeException());

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isNotFound());
    }

    // ✅ SEARCH
    @Test
    void shouldSearchBooks() throws Exception {

        when(bookService.searchBooksWithRatings("harry"))
                .thenReturn(List.of(new BookDto()));

        mockMvc.perform(get("/api/v1/books/search")
                        .param("query", "harry"))
                .andExpect(status().isOk());

        verify(bookService).searchBooksWithRatings("harry");
    }

    // ✅ POPULAR
    @Test
    void shouldReturnPopularBooks() throws Exception {

        when(bookService.findPopularBooks())
                .thenReturn(List.of(new BookDto()));

        mockMvc.perform(get("/api/v1/books/popular"))
                .andExpect(status().isOk());

        verify(bookService).findPopularBooks();
    }

    // ✅ TOP RATED
    @Test
    void shouldReturnTopRatedBooks() throws Exception {

        when(bookService.findTopRatedBooks())
                .thenReturn(List.of(new BookDto()));

        mockMvc.perform(get("/api/v1/books/top-rated"))
                .andExpect(status().isOk());

        verify(bookService).findTopRatedBooks();
    }

    // ✅ DELETE
    @Test
    void shouldDeleteBook() throws Exception {

        mockMvc.perform(delete("/api/v1/books/5"))
                .andExpect(status().isNoContent());

        verify(bookService).adminDeleteBook(5L);
    }
}
