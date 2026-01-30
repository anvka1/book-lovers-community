package pl.booklovers.bookloverscommunity.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "bookshelves")
public class Bookshelf {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // nazwa półki

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookshelfType type; // SYSTEM / CUSTOM

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Bookshelf() {}

    public Bookshelf(String name, BookshelfType type, User user) {
        this.name = name;
        this.type = type;
        this.user = user;
    }

}
