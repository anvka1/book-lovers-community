package pl.booklovers.bookloverscommunity.controller.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.ReviewDto;
import pl.booklovers.bookloverscommunity.service.ReviewService;
import pl.booklovers.bookloverscommunity.service.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books/{bookId}/review")
public class ReviewWebController {

    private final ReviewService reviewService;
    private final UserService userService;


    @GetMapping
    public String showForm(@PathVariable Long bookId, Model model) {

        Long userId = userService.getCurrentUserId();

        ReviewDto existing = reviewService.getUserReviewForBook(userId, bookId);

        ReviewDto dto;

        if (existing != null) {
            // istniejąca recenzja — edycja
            dto = existing;
        } else {
            // nowa recenzja — tworzymy DTO pod formularz
            dto = new ReviewDto();
            dto.setBookId(bookId);
        }

        model.addAttribute("review", dto);
        model.addAttribute("bookId", bookId);
        model.addAttribute("avgRating", reviewService.getAverageRating(bookId));
        model.addAttribute("reviewCount", reviewService.getReviewCount(bookId));

        return "reviews/form";
    }

    @PostMapping
    public String submit(
            @PathVariable Long bookId,
            @Valid @ModelAttribute("review") ReviewDto dto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("bookId", bookId);
            model.addAttribute("avgRating", reviewService.getAverageRating(bookId));
            model.addAttribute("reviewCount", reviewService.getReviewCount(bookId));
            return "reviews/form";
        }

        Long userId = userService.getCurrentUserId();
        ReviewDto existing = reviewService.getUserReviewForBook(userId, bookId);

        if (existing == null) {
            reviewService.createReview(userId, bookId, dto.getRating(), dto.getComment());
        } else {
            reviewService.updateReview(existing.getId(), userId, dto.getRating(), dto.getComment());
        }

        return "redirect:/books/" + bookId;
    }


    @PostMapping("/{reviewId}/delete")
    public String delete(
            @PathVariable Long bookId,
            @PathVariable Long reviewId
    ) {
        Long userId = userService.getCurrentUserId();
        reviewService.deleteReview(reviewId, userId);

        return "redirect:/books/" + bookId;
    }

}
