package pl.booklovers.bookloverscommunity.controller.web.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.booklovers.bookloverscommunity.service.ReviewService;

@Controller
@RequestMapping("/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewWebController {

    private final ReviewService reviewService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("reviews", reviewService.adminFindAll());
        return "admin/reviews-list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        reviewService.adminDelete(id);
        return "redirect:/admin/reviews";
    }
}
