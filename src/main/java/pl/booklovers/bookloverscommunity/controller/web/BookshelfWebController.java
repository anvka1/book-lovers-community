package pl.booklovers.bookloverscommunity.controller.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.booklovers.bookloverscommunity.dto.BookshelfDto;
import pl.booklovers.bookloverscommunity.dto.CreateShelfDto;
import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.service.BookshelfService;
import pl.booklovers.bookloverscommunity.service.UserService;
import pl.booklovers.bookloverscommunity.service.UserBookService;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/shelves")
public class BookshelfWebController {

    private final BookshelfService bookshelfService;
    private final UserService userService;
    private final UserBookService userBookService;

    @GetMapping
    public String listShelves(Model model) {
        Long userId = userService.getCurrentUserId();
        model.addAttribute("shelves", bookshelfService.getUserShelves(userId));
        return "bookshelves/list";
    }

    @PostMapping("/add")
    public String addShelf(
            @Valid @ModelAttribute("shelf") CreateShelfDto dto,
            BindingResult result,
            RedirectAttributes ra
    ) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Niepoprawna nazwa półki");
            return "redirect:/shelves";
        }

        Long userId = userService.getCurrentUserId();
        bookshelfService.createShelf(userId, dto.getName());

        ra.addFlashAttribute("added", true);
        return "redirect:/shelves";
    }



    @PostMapping("/delete/{id}")
    public String removeShelf(@PathVariable Long id, RedirectAttributes ra) {
        try {
            bookshelfService.deleteShelf(id);
            ra.addFlashAttribute("deleted", true);
        } catch (IllegalStateException ex) {
            ra.addFlashAttribute("error", "Nie możesz usunąć domyślnej półki!");
        }
        return "redirect:/shelves";
    }

    @GetMapping("/shelves/{id}")
    public String viewShelf(@PathVariable Long id, Model model) {

        Long userId = userService.getCurrentUserId();

        // sprawdzamy czy półka należy do użytkownika
        BookshelfDto shelf = bookshelfService.getShelfById(id);

        if (!shelf.getUserId().equals(userId)) {
            return "redirect:/shelves?error=forbidden";
        }

        // pobieramy książki na półce
        List<UserBookDto> books = userBookService.getBooksOnShelf(userId, id);

        model.addAttribute("shelf", shelf);
        model.addAttribute("books", books);

        return "bookshelves/view";
    }



}
