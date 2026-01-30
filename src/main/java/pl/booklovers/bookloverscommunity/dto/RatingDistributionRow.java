package pl.booklovers.bookloverscommunity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RatingDistributionRow {
    private Integer rating;
    private Long count;
}
