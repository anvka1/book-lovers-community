package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.service.UserBookService;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(UserBookRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserBookRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserBookService userBookService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long USER_ID = 1L;

    @BeforeEach
    void setup() {
        when(userService.getCurrentUserId()).thenReturn(USER_ID);
    }

    // ✅ GET all books
    @Test
    void shouldGetMyBooks() throws Exception {

        when(userBookService.getUserBooks(USER_ID))
                .thenReturn(List.of(new UserBookDto()));

        mockMvc.perform(get("/api/v1/user-books/me"))
                .andExpect(status().isOk());

        verify(userBookService).getUserBooks(USER_ID);
    }

    // ✅ GET books from shelf
    @Test
    void shouldGetBooksFromShelf() throws Exception {

        when(userBookService.getBooksOnShelf(USER_ID, 5L))
                .thenReturn(List.of(new UserBookDto()));

        mockMvc.perform(get("/api/v1/user-books/me")
                        .param("shelfId", "5"))
                .andExpect(status().isOk());

        verify(userBookService).getBooksOnShelf(USER_ID, 5L);
    }

    // ✅ ADD book
    @Test
    void shouldAddBookToShelf() throws Exception {

        UserBookDto dto = new UserBookDto();
        dto.setBookId(10L);
        dto.setBookshelfId(3L);

        mockMvc.perform(post("/api/v1/user-books/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(userBookService).addBookToShelf(USER_ID, 10L, 3L);
    }

    // ✅ MOVE book
    @Test
    void shouldMoveBook() throws Exception {

        mockMvc.perform(put("/api/v1/user-books/me/7")
                        .param("targetShelfId", "2"))
                .andExpect(status().isOk());

        verify(userBookService).moveBook(USER_ID, 7L, 2L);
    }

    // ✅ DELETE book
    @Test
    void shouldRemoveBook() throws Exception {

        mockMvc.perform(delete("/api/v1/user-books/me/7"))
                .andExpect(status().isNoContent());

        verify(userBookService).removeBook(USER_ID, 7L);
    }

    // ✅ readers count
    @Test
    void shouldReturnReadersCount() throws Exception {

        when(userBookService.getReadersCount(15L)).thenReturn(8);

        mockMvc.perform(get("/api/v1/user-books/books/15/readers"))
                .andExpect(status().isOk())
                .andExpect(content().string("8"));

        verify(userBookService).getReadersCount(15L);
    }
}
