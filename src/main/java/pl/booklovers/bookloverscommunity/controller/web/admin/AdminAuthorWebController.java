package pl.booklovers.bookloverscommunity.controller.web.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.booklovers.bookloverscommunity.dto.CreateAuthorDto;
import pl.booklovers.bookloverscommunity.service.AuthorService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/authors")
public class AdminAuthorWebController {

    private final AuthorService authorService;

    @GetMapping
    public String listAuthors(Model model) {
        model.addAttribute("authors", authorService.findAll());
        return "admin/authors-list";
    }

    @PostMapping("/add")
    public String addAuthor(
            @Valid @ModelAttribute("author") CreateAuthorDto dto,
            BindingResult result,
            RedirectAttributes ra
    ) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", "Niepoprawna nazwa autora");
            return "redirect:/admin/authors";
        }

        authorService.create(dto.getName());
        ra.addFlashAttribute("added", true);

        return "redirect:/admin/authors";
    }


    @PostMapping("/delete/{id}")
    public String deleteAuthor(@PathVariable Long id) {

        authorService.delete(id);

        return "redirect:/admin/authors";
    }

}
