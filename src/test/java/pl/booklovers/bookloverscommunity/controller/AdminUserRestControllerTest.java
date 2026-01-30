package pl.booklovers.bookloverscommunity.controller;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;

import pl.booklovers.bookloverscommunity.entity.User;
import pl.booklovers.bookloverscommunity.service.AdminUserService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminUserRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminUserRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminUserService adminUserService;

    // ✅ GET all users
    @Test
    void shouldReturnAllUsers() throws Exception {

        User user = new User();
        user.setId(1L);
        user.setUsername("admin");

        when(adminUserService.getAllUsers())
                .thenReturn(List.of(user));

        mockMvc.perform(get("/api/v1/admin/users"))
                .andExpect(status().isOk());

        verify(adminUserService).getAllUsers();
    }

    // ✅ BLOCK
    @Test
    void shouldBlockUser() throws Exception {

        mockMvc.perform(put("/api/v1/admin/users/5/block"))
                .andExpect(status().isOk());

        verify(adminUserService).blockUser(5L);
    }

    // ✅ UNBLOCK
    @Test
    void shouldUnblockUser() throws Exception {

        mockMvc.perform(put("/api/v1/admin/users/5/unblock"))
                .andExpect(status().isOk());

        verify(adminUserService).unblockUser(5L);
    }
}
