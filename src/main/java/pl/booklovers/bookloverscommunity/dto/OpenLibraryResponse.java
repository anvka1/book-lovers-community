package pl.booklovers.bookloverscommunity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenLibraryResponse {
    private List<BookDoc> docs;

    @Data
    public static class BookDoc {
        private String title;
        private List<String> author_name;
        private Integer first_publish_year;
        private List<String> isbn;
    }
}

