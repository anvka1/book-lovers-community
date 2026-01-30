package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EditProfileDtoTest {

    private Validator validator;

    @BeforeEach
    void setup() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldPassValidationForCorrectData() {

        EditProfileDto dto = new EditProfileDto();
        dto.setAvatarUrl("http://avatar.com/img.png");
        dto.setBio("Book lover");
        dto.setReadingGoal(50);

        var violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldFailWhenBioTooLong() {

        EditProfileDto dto = new EditProfileDto();
        dto.setBio("a".repeat(501));

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailWhenReadingGoalTooHigh() {

        EditProfileDto dto = new EditProfileDto();
        dto.setReadingGoal(2000);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }
}
