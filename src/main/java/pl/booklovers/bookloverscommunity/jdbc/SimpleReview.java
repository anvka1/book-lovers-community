package pl.booklovers.bookloverscommunity.jdbc;

public class SimpleReview {

    private Long id;
    private int rating;
    private String comment;

    public SimpleReview(Long id, int rating, String comment) {
        this.id = id;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }
}
