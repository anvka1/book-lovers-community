package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.BookshelfDto;
import pl.booklovers.bookloverscommunity.dto.CreateShelfDto;
import pl.booklovers.bookloverscommunity.service.BookshelfService;
import pl.booklovers.bookloverscommunity.service.UserService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(pl.booklovers.bookloverscommunity.controller.api.BookshelfRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookshelfRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookshelfService bookshelfService;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private final Long USER_ID = 1L;

    @BeforeEach
    void setup() {
        when(userService.getCurrentUserId()).thenReturn(USER_ID);
    }

    @Test
    void shouldReturnUserShelves() throws Exception {

        BookshelfDto dto = new BookshelfDto();
        dto.setId(10L);
        dto.setName("Fantasy");
        dto.setUserId(USER_ID);

        when(bookshelfService.getUserShelves(USER_ID))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/shelves/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Fantasy"));

        verify(bookshelfService).getUserShelves(USER_ID);
    }

    @Test
    void shouldReturnShelfWhenOwner() throws Exception {

        BookshelfDto dto = new BookshelfDto();
        dto.setId(10L);
        dto.setUserId(USER_ID);

        when(bookshelfService.getShelfById(10L))
                .thenReturn(dto);

        mockMvc.perform(get("/api/v1/shelves/10"))
                .andExpect(status().isOk());

        verify(bookshelfService).getShelfById(10L);
    }

    @Test
    void shouldReturnForbiddenWhenNotOwner() throws Exception {

        BookshelfDto dto = new BookshelfDto();
        dto.setId(10L);
        dto.setUserId(999L);

        when(bookshelfService.getShelfById(10L))
                .thenReturn(dto);

        mockMvc.perform(get("/api/v1/shelves/10"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldCreateShelf() throws Exception {

        CreateShelfDto dto = new CreateShelfDto();
        dto.setName("Sci-Fi");

        mockMvc.perform(post("/api/v1/shelves/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(bookshelfService)
                .createShelf(USER_ID, "Sci-Fi");
    }

    @Test
    void shouldFailValidationWhenNameBlank() throws Exception {

        CreateShelfDto dto = new CreateShelfDto();
        dto.setName("");

        mockMvc.perform(post("/api/v1/shelves/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());

        verify(bookshelfService, never())
                .createShelf(any(), any());
    }

    @Test
    void shouldDeleteShelf() throws Exception {

        BookshelfDto dto = new BookshelfDto();
        dto.setId(10L);
        dto.setUserId(USER_ID);

        when(bookshelfService.getShelfById(10L))
                .thenReturn(dto);

        mockMvc.perform(delete("/api/v1/shelves/10"))
                .andExpect(status().isNoContent());

        verify(bookshelfService).deleteShelf(10L);
    }

    @Test
    void shouldNotDeleteShelfWhenNotOwner() throws Exception {

        BookshelfDto dto = new BookshelfDto();
        dto.setId(10L);
        dto.setUserId(999L);

        when(bookshelfService.getShelfById(10L))
                .thenReturn(dto);

        mockMvc.perform(delete("/api/v1/shelves/10"))
                .andExpect(status().isForbidden());

        verify(bookshelfService, never())
                .deleteShelf(any());
    }
}
