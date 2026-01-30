package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.Set;

import jakarta.validation.ConstraintViolation;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

class BookDtoValidationTest {

    private final Validator validator;

    public BookDtoValidationTest() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldFailValidationWhenTitleIsBlank() {

        BookDto dto = new BookDto(
                1L,
                "", // invalid
                "Fantasy",
                1937,
                "1234567890",
                10L,
                "Tolkien",
                null,
                null
        );

        Set<ConstraintViolation<BookDto>> violations = validator.validate(dto);

        assertThat(violations, not(empty()));
    }
}
