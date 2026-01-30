package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BookshelfDto {

    // ID może być null przy tworzeniu nowej półki
    private Long id;

    @NotBlank(message = "Bookshelf name must not be blank")
    @Size(max = 100, message = "Bookshelf name must be at most 100 characters long")
    private String name;

    @NotBlank(message = "Bookshelf type must not be blank")
    private String type;

    @NotNull(message = "User ID is required")
    private Long userId;
}
