package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ProfileBackupDto {

    @Valid
    @NotNull(message = "Shelves list must not be null")
    private List<ShelfEntry> shelves;

    @Valid
    @NotNull(message = "Reviews list must not be null")
    private List<ReviewEntry> reviews;

    @Data
    public static class ShelfEntry {

        @NotBlank(message = "Shelf name must not be blank")
        @Size(max = 100, message = "Shelf name must be at most 100 characters long")
        private String name;

        @NotBlank(message = "Shelf type must not be blank")
        private String type;

        @NotNull(message = "Books list must not be null")
        private List<Long> books;
    }

    @Data
    public static class ReviewEntry {

        @NotNull(message = "Book ID is required")
        private Long bookId;

        @NotNull(message = "Rating is required")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating must be at most 5")
        private Integer rating;

        @Size(max = 1000, message = "Comment must be at most 1000 characters long")
        private String comment;
    }
}
