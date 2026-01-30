//package pl.booklovers.bookloverscommunity.controller.web.admin;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.test.web.servlet.MockMvc;
//import pl.booklovers.bookloverscommunity.dto.BookDto;
//import pl.booklovers.bookloverscommunity.entity.BookCategory;
//import pl.booklovers.bookloverscommunity.service.AuthorService;
//import pl.booklovers.bookloverscommunity.service.BookService;
//
//import java.util.List;
//
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//@WebMvcTest(
//        controllers = AdminBookWebController.class,
//        excludeAutoConfiguration = {
//                org.springframework.boot.autoconfigure.task.TaskSchedulingAutoConfiguration.class
//        }
//)
//@AutoConfigureMockMvc(addFilters = false)
//class AdminBookWebControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private BookService bookService;
//
//    @MockBean
//    private AuthorService authorService;
//
//    private BookDto createDto() {
//        BookDto dto = new BookDto();
//        dto.setId(1L);
//        dto.setTitle("Test Book");
//        return dto;
//    }
//
//    // ✅ LISTA
//    @Test
//    void shouldReturnBooksList() throws Exception {
//
//        when(bookService.adminGetAllBooks())
//                .thenReturn(List.of(createDto()));
//
//        mockMvc.perform(get("/admin/books"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("admin/books-list"))
//                .andExpect(model().attributeExists("books"));
//
//        verify(bookService).adminGetAllBooks();
//    }
//
//    // ✅ FORMULARZ ADD
//    @Test
//    void shouldReturnAddBookForm() throws Exception {
//
//        when(authorService.findAll()).thenReturn(List.of());
//
//        mockMvc.perform(get("/admin/books/add"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("admin/book-add"))
//                .andExpect(model().attributeExists("book"))
//                .andExpect(model().attributeExists("categories"))
//                .andExpect(model().attributeExists("authors"));
//    }
//
//    // ✅ SUBMIT ADD
//    @Test
//    void shouldCreateBook() throws Exception {
//
//        mockMvc.perform(post("/admin/books/add")
//                        .flashAttr("book", createDto()))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/admin/books"));
//
//        verify(bookService).adminCreateBook(org.mockito.ArgumentMatchers.any(BookDto.class));
//    }
//
//    // ✅ FORMULARZ EDIT
//    @Test
//    void shouldReturnEditForm() throws Exception {
//
//        when(bookService.getBookById(1L)).thenReturn(createDto());
//        when(authorService.findAll()).thenReturn(List.of());
//
//        mockMvc.perform(get("/admin/books/edit/1"))
//                .andExpect(status().isOk())
//                .andExpect(view().name("admin/book-edit"))
//                .andExpect(model().attributeExists("book"))
//                .andExpect(model().attributeExists("categories"))
//                .andExpect(model().attributeExists("authors"));
//
//        verify(bookService).getBookById(1L);
//    }
//
//    // ✅ DELETE
//    @Test
//    void shouldDeleteBook() throws Exception {
//
//        mockMvc.perform(get("/admin/books/delete/1"))
//                .andExpect(status().is3xxRedirection())
//                .andExpect(redirectedUrl("/admin/books"));
//
//        verify(bookService).adminDeleteBook(1L);
//    }
//}
