package pl.booklovers.bookloverscommunity.controller.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.booklovers.bookloverscommunity.service.UserBookService;
import pl.booklovers.bookloverscommunity.service.UserService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/userbooks")
public class UserBookWebController {

    private final UserBookService userBookService;
    private final UserService userService;

    /**
     * Lista książek użytkownika (opcjonalnie - do rozwoju)
     */
    @GetMapping
    public String list(Model model) {
        Long userId = userService.getCurrentUserId();
        model.addAttribute("userBooks", userBookService.getUserBooks(userId));
        return "userbooks/list";
    }

    /**
     * Dodanie książki na półkę + obsługa błędów
     */
    @PostMapping("/add")
    public String addToShelf(
            @RequestParam Long bookId,
            @RequestParam Long shelfId,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = userService.getCurrentUserId();

        try {
            userBookService.addBookToShelf(userId, bookId, shelfId);
            redirectAttributes.addFlashAttribute("success", "Książka została dodana na półkę!");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/books/" + bookId;
    }

    /**
     * Przenoszenie książki między półkami
     */
    @PostMapping("/move")
    public String moveBook(
            @RequestParam Long userBookId,
            @RequestParam Long targetShelfId,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = userService.getCurrentUserId();
        try {
            userBookService.moveBook(userId, userBookId, targetShelfId);
            redirectAttributes.addFlashAttribute("success", "Książkę przeniesiono!");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/shelves/" + targetShelfId;
    }

    /**
     * Usuwanie książki z półki
     */
    @PostMapping("/remove")
    public String removeBook(
            @RequestParam Long userBookId,
            @RequestParam Long shelfId,
            RedirectAttributes redirectAttributes
    ) {
        Long userId = userService.getCurrentUserId();

        try {
            userBookService.removeBook(userId, userBookId);
            redirectAttributes.addFlashAttribute("success", "Książka została usunięta z półki.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }

        return "redirect:/shelves/" + shelfId;
    }
}
