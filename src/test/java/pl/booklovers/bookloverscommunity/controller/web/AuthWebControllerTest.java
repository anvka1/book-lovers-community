package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    // ✅ LOGIN PAGE
    @Test
    void shouldReturnLoginPage() throws Exception {

        mockMvc.perform(get("/auth/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    // ✅ REGISTER PAGE
    @Test
    void shouldReturnRegisterPage() throws Exception {

        mockMvc.perform(get("/auth/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("registerUserDto"));
    }

    // ✅ REGISTER USER
    @Test
    void shouldRegisterUser() throws Exception {

        mockMvc.perform(post("/auth/register")
                        .param("username", "testUser")
                        .param("email", "test@test.com")
                        .param("password", "1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?registered=true"));

        verify(userService)
                .registerUser("testUser", "test@test.com", "1234");
    }

    // ✅ DELETE ACCOUNT
    @Test
    void shouldDeleteAccount() throws Exception {

        mockMvc.perform(get("/auth/account/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?deleted=true"));

        verify(userService).deleteCurrentUser();
    }
}
