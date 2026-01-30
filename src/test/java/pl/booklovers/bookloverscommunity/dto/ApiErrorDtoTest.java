package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ApiErrorDtoTest {

    @Test
    void shouldCreateApiErrorDtoUsingConstructor() {

        LocalDateTime now = LocalDateTime.now();

        ApiErrorDto dto = new ApiErrorDto(
                404,
                "NOT_FOUND",
                "Resource not found",
                now
        );

        assertEquals(404, dto.getStatus());
        assertEquals("NOT_FOUND", dto.getError());
        assertEquals("Resource not found", dto.getMessage());
        assertEquals(now, dto.getTimestamp());
    }
}
