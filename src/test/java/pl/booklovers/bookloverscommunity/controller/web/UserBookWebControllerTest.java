package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;

import pl.booklovers.bookloverscommunity.service.UserBookService;
import pl.booklovers.bookloverscommunity.service.UserService;

import java.util.List;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserBookWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserBookWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserBookService userBookService;

    @MockBean
    private UserService userService;

    // ✅ ADD SUCCESS
    @Test
    void shouldAddBookAndRedirectWithSuccess() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(post("/userbooks/add")
                        .param("bookId", "10")
                        .param("shelfId", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/10"))
                .andExpect(flash().attributeExists("success"));

        verify(userBookService).addBookToShelf(1L, 10L, 5L);
    }

    // ✅ ADD ERROR
    @Test
    void shouldRedirectWithErrorWhenAddingFails() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        doThrow(new IllegalStateException("Already added"))
                .when(userBookService)
                .addBookToShelf(1L, 10L, 5L);

        mockMvc.perform(post("/userbooks/add")
                        .param("bookId", "10")
                        .param("shelfId", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/10"))
                .andExpect(flash().attributeExists("error"));
    }

    // ✅ MOVE SUCCESS
    @Test
    void shouldMoveBook() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(post("/userbooks/move")
                        .param("userBookId", "7")
                        .param("targetShelfId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves/3"))
                .andExpect(flash().attributeExists("success"));

        verify(userBookService).moveBook(1L, 7L, 3L);
    }

    // ✅ REMOVE SUCCESS
    @Test
    void shouldRemoveBook() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(post("/userbooks/remove")
                        .param("userBookId", "7")
                        .param("shelfId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves/3"))
                .andExpect(flash().attributeExists("success"));

        verify(userBookService).removeBook(1L, 7L);
    }

    // ✅ REMOVE ERROR
    @Test
    void shouldRedirectWithErrorWhenRemoveFails() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        doThrow(new RuntimeException("error"))
                .when(userBookService)
                .removeBook(1L, 7L);

        mockMvc.perform(post("/userbooks/remove")
                        .param("userBookId", "7")
                        .param("shelfId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }
}
