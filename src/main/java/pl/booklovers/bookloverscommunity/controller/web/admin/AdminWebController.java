package pl.booklovers.bookloverscommunity.controller.web.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.booklovers.bookloverscommunity.service.BookService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminWebController {

    private final BookService bookService;

    @GetMapping
    public String adminHome(Model model) {
        model.addAttribute("books", bookService.getAllBooksWithRatings());
        return "admin/dashboard";
    }


}
