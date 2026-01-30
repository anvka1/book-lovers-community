package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.BookshelfDto;
import pl.booklovers.bookloverscommunity.dto.CreateShelfDto;
import pl.booklovers.bookloverscommunity.service.BookshelfService;
import pl.booklovers.bookloverscommunity.service.UserBookService;
import pl.booklovers.bookloverscommunity.service.UserService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookshelfWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookshelfWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private BookshelfService bookshelfService;
    @MockBean private UserService userService;
    @MockBean private UserBookService userBookService;

    private BookshelfDto shelf() {
        BookshelfDto dto = new BookshelfDto();
        dto.setId(1L);
        dto.setUserId(1L);
        dto.setName("Test Shelf");
        return dto;
    }

    // ✅ LIST
    @Test
    void shouldReturnShelvesList() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(bookshelfService.getUserShelves(1L))
                .thenReturn(List.of(shelf()));

        mockMvc.perform(get("/shelves"))
                .andExpect(status().isOk())
                .andExpect(view().name("bookshelves/list"))
                .andExpect(model().attributeExists("shelves"));
    }

    // ✅ ADD shelf OK
    @Test
    void shouldAddShelf() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(post("/shelves/add")
                        .param("name", "New Shelf"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves"))
                .andExpect(flash().attributeExists("added"));

        verify(bookshelfService).createShelf(1L, "New Shelf");
    }

    // ✅ VALIDATION ERROR
    @Test
    void shouldReturnErrorWhenShelfNameInvalid() throws Exception {

        mockMvc.perform(post("/shelves/add")
                        .param("name", "")) // @NotBlank
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves"))
                .andExpect(flash().attributeExists("error"));

        verify(bookshelfService, never())
                .createShelf(any(), any());
    }

    // ✅ DELETE OK
    @Test
    void shouldDeleteShelf() throws Exception {

        mockMvc.perform(post("/shelves/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves"))
                .andExpect(flash().attributeExists("deleted"));

        verify(bookshelfService).deleteShelf(1L);
    }

    // ✅ DELETE system shelf -> exception
    @Test
    void shouldReturnErrorWhenDeletingSystemShelf() throws Exception {

        doThrow(new IllegalStateException())
                .when(bookshelfService).deleteShelf(1L);

        mockMvc.perform(post("/shelves/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves"))
                .andExpect(flash().attributeExists("error"));
    }

    // ✅ VIEW shelf OK
    @Test
    void shouldViewShelf() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(bookshelfService.getShelfById(1L)).thenReturn(shelf());
        when(userBookService.getBooksOnShelf(1L, 1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/shelves/shelves/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("bookshelves/view"))
                .andExpect(model().attributeExists("books"));
    }

    // ✅ FORBIDDEN shelf
    @Test
    void shouldRedirectWhenShelfNotOwned() throws Exception {

        BookshelfDto чужa = new BookshelfDto();
        чужa.setId(1L);
        чужa.setUserId(999L);

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(bookshelfService.getShelfById(1L)).thenReturn(чужa);

        mockMvc.perform(get("/shelves/shelves/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/shelves?error=forbidden"));
    }
}
