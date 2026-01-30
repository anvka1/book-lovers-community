package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDto {

    // ID może być null przy tworzeniu nowej książki
    private Long id;

    @NotBlank(message = "Title must not be blank")
    @Size(max = 255, message = "Title must be at most 255 characters long")
    private String title;

    @NotBlank(message = "Category must not be blank")
    private String category;

    @NotNull(message = "Publication year is required")
    @Min(value = 1000, message = "Publication year must be after 1000")
    @Max(value = 2100, message = "Publication year must be before 2100")
    private Integer publicationYear;

    @NotBlank(message = "ISBN must not be blank")
    @Size(min = 10, max = 17, message = "ISBN must be between 10 and 17 characters")
    private String isbn;

    // relacja z autorem (wymagane przy zapisie)
    @NotNull(message = "Author ID is required")
    private Long authorId;

    // pole tylko do wyświetlania
    private String authorName;

    // pola wyliczeniowe / statystyczne (read-only)
    private Double avgRating;
    private Long reviewCount;
}
