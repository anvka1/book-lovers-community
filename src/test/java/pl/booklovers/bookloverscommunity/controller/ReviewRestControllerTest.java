package pl.booklovers.bookloverscommunity.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.dto.RatingDistributionRow;
import pl.booklovers.bookloverscommunity.service.ReviewService;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(ReviewRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private UserService userService;

    private final Long USER_ID = 1L;

    @BeforeEach
    void setup() {
        when(userService.getCurrentUserId()).thenReturn(USER_ID);
    }

    // ✅ get reviews
    @Test
     void shouldGetReviewsForBook() throws Exception {

        when(reviewService.getReviewsForBook(5L))
                .thenReturn(List.of(new ReviewDto()));

        mockMvc.perform(get("/api/v1/reviews/books/5"))
                .andExpect(status().isOk());

        verify(reviewService).getReviewsForBook(5L);
    }

    // ✅ stats
    @Test
    void shouldGetBookStats() throws Exception {

        when(reviewService.getAverageRating(5L)).thenReturn(4.5);
        when(reviewService.getReviewCount(5L)).thenReturn(10L);
        when(reviewService.getRatingDistribution(5L))
                .thenReturn(List.of(new RatingDistributionRow(5, 7L)));

        mockMvc.perform(get("/api/v1/reviews/books/5/stats"))
                .andExpect(status().isOk());

        verify(reviewService).getAverageRating(5L);
        verify(reviewService).getReviewCount(5L);
        verify(reviewService).getRatingDistribution(5L);
    }

    // ✅ create review
    @Test
    void shouldCreateReview() throws Exception {

        mockMvc.perform(post("/api/v1/reviews/books/3")
                        .param("rating", "5")
                        .param("comment", "Great book"))
                .andExpect(status().isCreated());

        verify(reviewService)
                .createReview(USER_ID, 3L, 5, "Great book");
    }

    // ✅ update review
    @Test
    void shouldUpdateReview() throws Exception {

        mockMvc.perform(put("/api/v1/reviews/8")
                        .param("rating", "4")
                        .param("comment", "Updated"))
                .andExpect(status().isOk());

        verify(reviewService)
                .updateReview(8L, USER_ID, 4, "Updated");
    }

    // ✅ delete review
    @Test
    void shouldDeleteReview() throws Exception {

        mockMvc.perform(delete("/api/v1/reviews/8"))
                .andExpect(status().isNoContent());

        verify(reviewService)
                .deleteReview(8L, USER_ID);
    }

    // ✅ admin list
    @Test
    void shouldReturnAllReviewsForAdmin() throws Exception {

        when(reviewService.adminFindAll())
                .thenReturn(List.of(new ReviewDto()));

        mockMvc.perform(get("/api/v1/reviews/admin"))
                .andExpect(status().isOk());

        verify(reviewService).adminFindAll();
    }

    // ✅ admin delete
    @Test
    void shouldDeleteReviewAsAdmin() throws Exception {

        mockMvc.perform(delete("/api/v1/reviews/admin/4"))
                .andExpect(status().isNoContent());

        verify(reviewService).adminDelete(4L);
    }
}
