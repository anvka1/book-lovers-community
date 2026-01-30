package pl.booklovers.bookloverscommunity.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RatingDistributionRowTest {

    @Test
    void shouldCreateObjectUsingAllArgsConstructor() {

        RatingDistributionRow row = new RatingDistributionRow(5, 10L);

        assertEquals(5, row.getRating());
        assertEquals(10L, row.getCount());
    }

    @Test
    void shouldUpdateValuesUsingSetters() {

        RatingDistributionRow row = new RatingDistributionRow(1, 2L);

        row.setRating(4);
        row.setCount(20L);

        assertEquals(4, row.getRating());
        assertEquals(20L, row.getCount());
    }
}
