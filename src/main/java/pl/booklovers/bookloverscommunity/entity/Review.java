package pl.booklovers.bookloverscommunity.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(
        name = "reviews",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "book_id"})
)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // użytkownik który ocenia
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // książka której dotyczy ocena
    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // ocena, np. 1–10
    @Column(nullable = false)
    private int rating;

    // treść recenzji
    @Column(length = 2000)
    private String comment;

    public Review() {}

    public Review(User user, Book book, int rating, String comment) {
        this.user = user;
        this.book = book;
        this.rating = rating;
        this.comment = comment;
    }
}
