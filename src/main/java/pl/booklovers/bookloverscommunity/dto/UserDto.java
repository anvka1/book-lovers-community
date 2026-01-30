package pl.booklovers.bookloverscommunity.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private String role;

    private boolean enabled;

    private String avatarUrl;
    private String bio;

    private Integer readingGoal;       // cel roczny np. 20 książek
    private Integer booksReadThisYear; // obecnie przeczytane
    private LocalDate joinedAt;        // kiedy założono konto
}

