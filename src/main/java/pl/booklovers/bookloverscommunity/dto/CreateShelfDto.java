package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateShelfDto {

    @NotBlank(message = "Nazwa półki nie może być pusta")
    @Size(max = 50, message = "Nazwa półki może mieć maksymalnie 50 znaków")
    private String name;
}
