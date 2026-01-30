package pl.booklovers.bookloverscommunity.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.RegisterUserDto;
import pl.booklovers.bookloverscommunity.dto.UserDto;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(UserRestController.class)
class UserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnCurrentUser() throws Exception {

        UserDto dto = new UserDto();
        dto.setId(1L);
        dto.setUsername("testUser");

        when(userService.getCurrentUserProfile()).thenReturn(dto);

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testUser"));

        verify(userService).getCurrentUserProfile();
    }

    @Test
    void shouldRegisterUser() throws Exception {

        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("newUser");
        dto.setEmail("test@test.com");
        dto.setPassword("password123");


        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        verify(userService).registerUser(
                dto.getUsername(),
                dto.getEmail(),
                dto.getPassword()
        );
    }

    @Test
    void shouldUpdateProfile() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(put("/api/v1/users/me")
                        .param("avatarUrl", "avatar.png")
                        .param("bio", "hello")
                        .param("readingGoal", "12"))
                .andExpect(status().isOk());

        verify(userService).updateProfile(
                1L,
                "avatar.png",
                "hello",
                12
        );
    }

    @Test
    void shouldDeleteAccount() throws Exception {

        mockMvc.perform(delete("/api/v1/users/me"))
                .andExpect(status().isNoContent());

        verify(userService).deleteCurrentUser();
    }
}
