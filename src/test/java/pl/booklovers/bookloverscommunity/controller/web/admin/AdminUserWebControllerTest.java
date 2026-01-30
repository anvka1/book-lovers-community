package pl.booklovers.bookloverscommunity.controller.web.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.service.AdminUserService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminUserWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminUserWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminUserService adminUserService;

    // ✅ LIST USERS
    @Test
    void shouldReturnUsersList() throws Exception {

        when(adminUserService.getAllUsers())
                .thenReturn(List.of());

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users-list"))
                .andExpect(model().attributeExists("users"));

        verify(adminUserService).getAllUsers();
    }

    // ✅ BLOCK USER
    @Test
    void shouldBlockUser() throws Exception {

        mockMvc.perform(post("/admin/users/block/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        verify(adminUserService).blockUser(1L);
    }

    // ✅ UNBLOCK USER
    @Test
    void shouldUnblockUser() throws Exception {

        mockMvc.perform(post("/admin/users/unblock/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        verify(adminUserService).unblockUser(1L);
    }
}
