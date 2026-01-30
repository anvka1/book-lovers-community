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
public class ReviewDto {

    // ID może być null przy tworzeniu nowej recenzji
    private Long id;

    @NotNull(message = "Book ID is required")
    private Long bookId;

    // userId zwykle pochodzi z kontekstu bezpieczeństwa,
    // więc nie wymuszamy walidacji
    private Long userId;

    // pole tylko do wyświetlania
    private String username;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 10, message = "Rating must be at most 5")
    private int rating;

    @Size(max = 1000, message = "Comment must be at most 1000 characters long")
    private String comment;

    // pole tylko do wyświetlania
    private String bookTitle;
}
