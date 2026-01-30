package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class RegisterUserDtoTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldPassValidationForCorrectData() {

        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("reader123");
        dto.setEmail("reader@test.com");
        dto.setPassword("strongPassword");

        var violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailWhenUsernameTooShort() {

        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("ab");
        dto.setEmail("reader@test.com");
        dto.setPassword("strongPassword");

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenEmailInvalid() {

        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("reader123");
        dto.setEmail("bad-email");
        dto.setPassword("strongPassword");

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenPasswordTooShort() {

        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("reader123");
        dto.setEmail("reader@test.com");
        dto.setPassword("123");

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }
}
