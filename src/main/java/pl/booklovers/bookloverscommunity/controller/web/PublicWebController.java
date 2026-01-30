package pl.booklovers.bookloverscommunity.controller.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.booklovers.bookloverscommunity.service.BookService;

@Controller
@RequiredArgsConstructor
public class PublicWebController {

    private final BookService bookService;

    @GetMapping("/")
    public String homepage(Model model) {
        model.addAttribute("popularBooks", bookService.findPopularBooks());
        model.addAttribute("topRatedBooks", bookService.findTopRatedBooks());
        return "index";
    }
}
