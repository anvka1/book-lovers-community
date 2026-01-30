package pl.booklovers.bookloverscommunity.controller.web.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.entity.BookCategory;
import pl.booklovers.bookloverscommunity.service.BookService;
import pl.booklovers.bookloverscommunity.service.AuthorService;
import pl.booklovers.bookloverscommunity.service.OpenLibraryImportService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/books")
public class AdminBookWebController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final OpenLibraryImportService openLibraryImportService;

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.adminGetAllBooks());
        return "admin/books-list";
    }

    @GetMapping("/add")
    public String addBookForm(Model model) {
        model.addAttribute("book", new BookDto());
        model.addAttribute("categories", BookCategory.values());
        model.addAttribute("authors", authorService.findAll());
        return "admin/book-add";
    }

    @PostMapping("/add")
    public String addBookSubmit(@ModelAttribute("book") BookDto bookDto) {
        bookService.adminCreateBook(bookDto);
        return "redirect:/admin/books";
    }

    @GetMapping("/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        var book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("categories", BookCategory.values());
        model.addAttribute("authors", authorService.findAll());
        return "admin/book-edit";
    }

    @PostMapping("/edit")
    public String updateBook(
            @Valid @ModelAttribute("book") BookDto bookDto,
            BindingResult result,
            Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("categories", BookCategory.values());
            model.addAttribute("authors", authorService.findAll());
            return "admin/book-edit";
        }

        bookService.adminUpdateBook(bookDto);
        return "redirect:/admin/books";
    }


    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.adminDeleteBook(id);
        return "redirect:/admin/books";
    }

    @GetMapping("/import")
    public String importBooks(@RequestParam String q) {

        int count = openLibraryImportService.importBooks(q);

        return "redirect:/admin?imported=" + count;
    }




}
