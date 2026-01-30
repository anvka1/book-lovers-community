package pl.booklovers.bookloverscommunity.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private Author author;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookCategory category;


    private Integer publicationYear;

    @Column(unique = true, nullable = true)
    private String isbn;

    @OneToMany(mappedBy = "book",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private List<UserBook> userBooks = new ArrayList<>();


    @OneToMany(
            mappedBy = "book",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<Review> reviews = new ArrayList<>();

    // --- konstruktory ---
    public Book() {
    }

    public Book(String title, Author author, Integer publicationYear, BookCategory category) {
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.category = category;
    }


}
