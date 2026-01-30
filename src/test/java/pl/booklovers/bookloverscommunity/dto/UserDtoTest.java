package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

class UserDtoTest {

    @Test
    void shouldSetAndGetAllFields() {
        UserDto dto = new UserDto();

        LocalDate date = LocalDate.of(2024, 1, 1);

        dto.setId(1L);
        dto.setUsername("testUser");
        dto.setEmail("test@mail.com");
        dto.setRole("USER");
        dto.setEnabled(true);
        dto.setAvatarUrl("avatar.png");
        dto.setBio("Book lover");
        dto.setReadingGoal(20);
        dto.setBooksReadThisYear(5);
        dto.setJoinedAt(date);

        assertThat(dto.getId(), equalTo(1L));
        assertThat(dto.getUsername(), equalTo("testUser"));
        assertThat(dto.getEmail(), equalTo("test@mail.com"));
        assertThat(dto.getRole(), equalTo("USER"));
        assertThat(dto.isEnabled(), equalTo(true));
        assertThat(dto.getAvatarUrl(), equalTo("avatar.png"));
        assertThat(dto.getBio(), equalTo("Book lover"));
        assertThat(dto.getReadingGoal(), equalTo(20));
        assertThat(dto.getBooksReadThisYear(), equalTo(5));
        assertThat(dto.getJoinedAt(), equalTo(date));
    }
}
