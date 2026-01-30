package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserBookDto {

    // ID encji user_book – null przy tworzeniu
    private Long id;

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotNull(message = "Bookshelf ID is required")
    private Long bookshelfId;

    // pola pomocnicze / tylko do wyświetlania lub backupu
    private String isbn;
    private String bookAuthor;
    private String bookTitle;
    private String bookshelfName;
}
