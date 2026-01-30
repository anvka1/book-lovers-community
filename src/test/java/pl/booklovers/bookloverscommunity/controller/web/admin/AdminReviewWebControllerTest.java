package pl.booklovers.bookloverscommunity.controller.web.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.booklovers.bookloverscommunity.service.ReviewService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminReviewWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class AdminReviewWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    // ✅ LISTA RECENZJI
    @Test
    void shouldReturnReviewsList() throws Exception {

        when(reviewService.adminFindAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/admin/reviews"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reviews-list"))
                .andExpect(model().attributeExists("reviews"));

        verify(reviewService).adminFindAll();
    }

    // ✅ USUWANIE RECENZJI
    @Test
    void shouldDeleteReview() throws Exception {

        mockMvc.perform(get("/admin/reviews/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/reviews"));

        verify(reviewService).adminDelete(1L);
    }
}
