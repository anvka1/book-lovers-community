package pl.booklovers.bookloverscommunity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApiErrorDto {

    private int status;
    private String error;
    private String message;
    private LocalDateTime timestamp;
}
