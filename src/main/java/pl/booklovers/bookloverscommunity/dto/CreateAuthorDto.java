package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAuthorDto {

    @NotBlank(message = "Imię i nazwisko autora nie może być puste")
    @Size(max = 100, message = "Nazwa autora może mieć maksymalnie 100 znaków")
    private String name;
}
