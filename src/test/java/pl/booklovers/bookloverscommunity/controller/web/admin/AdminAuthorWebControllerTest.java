package pl.booklovers.bookloverscommunity.controller.web.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.CreateAuthorDto;
import pl.booklovers.bookloverscommunity.service.AuthorService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminAuthorWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminAuthorWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthorService authorService;

    // ✅ LIST
    @Test
    void shouldReturnAuthorsList() throws Exception {

        when(authorService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/authors"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/authors-list"))
                .andExpect(model().attributeExists("authors"));

        verify(authorService).findAll();
    }

    // ✅ SUCCESS ADD
    @Test
    void shouldAddAuthor() throws Exception {

        CreateAuthorDto dto = new CreateAuthorDto();
        dto.setName("Tolkien");

        mockMvc.perform(post("/admin/authors/add")
                        .flashAttr("author", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/authors"));

        verify(authorService).create("Tolkien");
    }

    // 🔥 MEGA WAŻNY TEST — validation branch
    // daje dużo coverage!
    @Test
    void shouldRedirectWhenValidationFails() throws Exception {

        CreateAuthorDto dto = new CreateAuthorDto(); // brak name -> @NotBlank

        mockMvc.perform(post("/admin/authors/add")
                        .flashAttr("author", dto))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/authors"));

    }


}
