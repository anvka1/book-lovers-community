package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.ui.Model;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.service.BookService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PublicWebController.class)
@AutoConfigureMockMvc(addFilters = false)

class PublicWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    private BookDto createDto() {
        BookDto dto = new BookDto();
        dto.setId(1L);
        dto.setTitle("Test Book");
        return dto;
    }

    @Test
    void shouldReturnHomepageWithBooks() throws Exception {

        when(bookService.findPopularBooks())
                .thenReturn(List.of(createDto()));

        when(bookService.findTopRatedBooks())
                .thenReturn(List.of(createDto()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("popularBooks"))
                .andExpect(model().attributeExists("topRatedBooks"));

        verify(bookService).findPopularBooks();
        verify(bookService).findTopRatedBooks();
    }

    @Test
    void shouldReturnIndexWithPopularBooks() throws Exception {

        when(bookService.findPopularBooks())
                .thenReturn(List.of(createDto()));

        when(bookService.findTopRatedBooks())
                .thenReturn(List.of(createDto()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("popularBooks"))
                .andExpect(model().attributeExists("topRatedBooks"));

        verify(bookService).findPopularBooks();
        verify(bookService).findTopRatedBooks();
    }

}
