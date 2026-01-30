package pl.booklovers.bookloverscommunity.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;

import static org.junit.jupiter.api.Assertions.*;

class ProfileBackupDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldSetAndGetFieldsCorrectly() {

        ProfileBackupDto.ShelfEntry shelf = new ProfileBackupDto.ShelfEntry();
        shelf.setName("Favorites");
        shelf.setType("PRIVATE");
        shelf.setBooks(List.of(1L, 2L));

        ProfileBackupDto.ReviewEntry review = new ProfileBackupDto.ReviewEntry();
        review.setBookId(1L);
        review.setRating(5);
        review.setComment("Great book!");

        ProfileBackupDto dto = new ProfileBackupDto();
        dto.setShelves(List.of(shelf));
        dto.setReviews(List.of(review));

        assertEquals(1, dto.getShelves().size());
        assertEquals("Favorites", dto.getShelves().get(0).getName());

        assertEquals(1, dto.getReviews().size());
        assertEquals(5, dto.getReviews().get(0).getRating());
    }

    @Test
    void shouldFailValidationWhenShelvesIsNull() {

        ProfileBackupDto dto = new ProfileBackupDto();
        dto.setShelves(null);
        dto.setReviews(List.of());

        Set<ConstraintViolation<ProfileBackupDto>> violations =
                validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailValidationForInvalidShelfEntry() {

        ProfileBackupDto.ShelfEntry shelf = new ProfileBackupDto.ShelfEntry();
        shelf.setName(""); // invalid
        shelf.setType("");
        shelf.setBooks(null);

        ProfileBackupDto dto = new ProfileBackupDto();
        dto.setShelves(List.of(shelf));
        dto.setReviews(List.of());

        Set<ConstraintViolation<ProfileBackupDto>> violations =
                validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    @Test
    void shouldFailValidationForInvalidReview() {

        ProfileBackupDto.ReviewEntry review = new ProfileBackupDto.ReviewEntry();
        review.setBookId(null);
        review.setRating(6); // max 5
        review.setComment("A".repeat(1001)); // too long

        ProfileBackupDto dto = new ProfileBackupDto();
        dto.setShelves(List.of());
        dto.setReviews(List.of(review));

        Set<ConstraintViolation<ProfileBackupDto>> violations =
                validator.validate(dto);

        assertFalse(violations.isEmpty());
    }
}
