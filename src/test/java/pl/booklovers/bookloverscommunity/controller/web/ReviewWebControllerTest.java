package pl.booklovers.bookloverscommunity.controller.web;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.test.web.servlet.MockMvc;

import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.service.ReviewService;
import pl.booklovers.bookloverscommunity.service.UserService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewWebController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private UserService userService;

    // ✅ FORM - new review
    @Test
    void shouldShowNewReviewForm() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(reviewService.getUserReviewForBook(1L, 5L)).thenReturn(null);
        when(reviewService.getAverageRating(5L)).thenReturn(4.5);
        when(reviewService.getReviewCount(5L)).thenReturn(10L);

        mockMvc.perform(get("/books/5/review"))
                .andExpect(status().isOk())
                .andExpect(view().name("reviews/form"))
                .andExpect(model().attributeExists("review"))
                .andExpect(model().attributeExists("bookId"));
    }

    // ✅ FORM - edit existing
    @Test
    void shouldShowEditReviewForm() throws Exception {

        ReviewDto dto = new ReviewDto();
        dto.setId(2L);
        dto.setRating(5);
        dto.setComment("Great");

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(reviewService.getUserReviewForBook(1L, 5L)).thenReturn(dto);
        when(reviewService.getAverageRating(5L)).thenReturn(4.5);
        when(reviewService.getReviewCount(5L)).thenReturn(10L);

        mockMvc.perform(get("/books/5/review"))
                .andExpect(status().isOk())
                .andExpect(view().name("reviews/form"));
    }

    // ✅ CREATE
    @Test
    void shouldCreateReview() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(reviewService.getUserReviewForBook(1L, 5L)).thenReturn(null);

        mockMvc.perform(post("/books/5/review")
                        .param("rating", "5")
                        .param("comment", "Great"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/5"));

        verify(reviewService)
                .createReview(1L, 5L, 5, "Great");
    }

    // ✅ UPDATE
    @Test
    void shouldUpdateReview() throws Exception {

        ReviewDto existing = new ReviewDto();
        existing.setId(2L);

        when(userService.getCurrentUserId()).thenReturn(1L);
        when(reviewService.getUserReviewForBook(1L, 5L)).thenReturn(existing);

        mockMvc.perform(post("/books/5/review")
                        .param("rating", "4")
                        .param("comment", "Updated"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/5"));

        verify(reviewService)
                .updateReview(2L, 1L, 4, "Updated");
    }

    // ✅ DELETE
    @Test
    void shouldDeleteReview() throws Exception {

        when(userService.getCurrentUserId()).thenReturn(1L);

        mockMvc.perform(post("/books/5/review/3/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books/5"));

        verify(reviewService).deleteReview(3L, 1L);
    }
}
