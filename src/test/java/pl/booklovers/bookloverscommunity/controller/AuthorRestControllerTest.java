package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pl.booklovers.bookloverscommunity.dto.CreateAuthorDto;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.service.AuthorService;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthorRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthorRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthorService authorService;

    @Autowired
    private ObjectMapper objectMapper;

    // ✅ GET ALL
    @Test
    void shouldReturnAllAuthors() throws Exception {

        Author author = new Author();
        author.setId(1L);
        author.setName("Rowling");

        when(authorService.findAll())
                .thenReturn(List.of(author));

        mockMvc.perform(get("/api/v1/authors"))
                .andExpect(status().isOk());

        verify(authorService).findAll();
    }

    // ✅ GET BY ID
    @Test
    void shouldReturnAuthorById() throws Exception {

        Author author = new Author();
        author.setId(1L);
        author.setName("Rowling");

        when(authorService.findAll())
                .thenReturn(List.of(author));

        mockMvc.perform(get("/api/v1/authors/1"))
                .andExpect(status().isOk());
    }

    // ✅ 404
    @Test
    void shouldReturn404WhenAuthorNotFound() throws Exception {

        when(authorService.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/authors/1"))
                .andExpect(status().isNotFound());
    }

    // ✅ CREATE
    @Test
    void shouldCreateAuthor() throws Exception {

        CreateAuthorDto dto = new CreateAuthorDto();
        dto.setName("Tolkien"); // ważne jeśli masz @NotBlank

        mockMvc.perform(post("/api/v1/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(authorService).create("Tolkien");
    }

    // ✅ DELETE
    @Test
    void shouldDeleteAuthor() throws Exception {

        mockMvc.perform(delete("/api/v1/authors/1"))
                .andExpect(status().isNoContent());

        verify(authorService).delete(1L);
    }

    // ✅ DELETE -> 404
    @Test
    void shouldReturn404WhenDeletingMissingAuthor() throws Exception {

        doThrow(new RuntimeException())
                .when(authorService).delete(1L);

        mockMvc.perform(delete("/api/v1/authors/1"))
                .andExpect(status().isNotFound());
    }
}
