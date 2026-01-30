package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateAuthorDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void shouldPassValidation() {

        CreateAuthorDto dto = new CreateAuthorDto();
        dto.setName("Stephen King");

        Set<ConstraintViolation<CreateAuthorDto>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailWhenNameBlank() {

        CreateAuthorDto dto = new CreateAuthorDto();
        dto.setName("");

        Set<ConstraintViolation<CreateAuthorDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }
}
