package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditProfileDto {

    @Size(max = 255, message = "Avatar URL może mieć maksymalnie 255 znaków")
    private String avatarUrl;

    @Size(max = 500, message = "Bio może mieć maksymalnie 500 znaków")
    private String bio;

    @Min(value = 0, message = "Cel czytelniczy nie może być ujemny")
    @Max(value = 1000, message = "Cel czytelniczy jest zbyt duży")
    private Integer readingGoal;
}
