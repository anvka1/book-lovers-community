package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.dto.UserDto;

import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    // ✅ PROFILE VIEW
    @Test
    void shouldReturnProfileView() throws Exception {

        when(userService.getCurrentUserProfile())
                .thenReturn(new UserDto());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/profile"))
                .andExpect(model().attributeExists("user"));
    }

    // ✅ EDIT FORM
    @Test
    void shouldReturnEditProfileView() throws Exception {

        UserDto profile = new UserDto();
        profile.setAvatarUrl("avatar");
        profile.setBio("bio");
        profile.setReadingGoal(10);

        when(userService.getCurrentUserProfile())
                .thenReturn(profile);

        mockMvc.perform(get("/profile/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/profile_edit"))
                .andExpect(model().attributeExists("user"));
    }

    // ✅ UPDATE SUCCESS
    @Test
    void shouldUpdateProfileAndRedirect() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(post("/profile/edit")
                        .param("avatarUrl", "avatar")
                        .param("bio", "bio")
                        .param("readingGoal", "12"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile?updated=true"));

        verify(userService).updateProfile(
                1L,
                "avatar",
                "bio",
                12
        );
    }


    @Test
    void shouldReturnEditViewWhenReadingGoalNegative() throws Exception {

        mockMvc.perform(post("/profile/edit")
                        .param("avatarUrl", "")
                        .param("bio", "bio")
                        .param("readingGoal", "-5"))
                .andExpect(status().isOk())
                .andExpect(view().name("user/profile_edit"))
                .andExpect(model().hasErrors());
    }


    // ✅ DELETE ACCOUNT
//    @Test
//    void shouldDeleteAccountAndRedirect() throws Exception {
//
//        mockMvc.perform(get("/profile/delete"))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/auth/logout"));
//
//        verify(userService).deleteCurrentUser();
//    }
}
