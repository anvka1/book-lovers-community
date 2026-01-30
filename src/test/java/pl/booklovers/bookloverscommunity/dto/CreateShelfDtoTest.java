package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateShelfDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldPassValidationWhenNameIsCorrect() {

        CreateShelfDto dto = new CreateShelfDto();
        dto.setName("Ulubione");

        Set<ConstraintViolation<CreateShelfDto>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailValidationWhenNameIsBlank() {

        CreateShelfDto dto = new CreateShelfDto();
        dto.setName("");

        Set<ConstraintViolation<CreateShelfDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());

        assertEquals(
                "Nazwa półki nie może być pusta",
                violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldFailValidationWhenNameIsTooLong() {

        CreateShelfDto dto = new CreateShelfDto();
        dto.setName("A".repeat(51)); // przekracza limit

        Set<ConstraintViolation<CreateShelfDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());

        assertEquals(
                "Nazwa półki może mieć maksymalnie 50 znaków",
                violations.iterator().next().getMessage()
        );
    }

    @Test
    void shouldAllowNameWithExactly50Characters() {

        CreateShelfDto dto = new CreateShelfDto();
        dto.setName("A".repeat(50));

        Set<ConstraintViolation<CreateShelfDto>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }
}
