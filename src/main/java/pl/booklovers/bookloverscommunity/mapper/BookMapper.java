package pl.booklovers.bookloverscommunity.mapper;

import pl.booklovers.bookloverscommunity.dto.BookDto;
import pl.booklovers.bookloverscommunity.entity.Author;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.BookCategory;

public class BookMapper {

    public static BookDto toDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setCategory(book.getCategory().name());
        dto.setPublicationYear(book.getPublicationYear());
        dto.setIsbn(book.getIsbn());

        // dane autora
        if (book.getAuthor() != null) {
            dto.setAuthorId(book.getAuthor().getId());
            dto.setAuthorName(book.getAuthor().getName());
        }

        return dto;
    }


    public static Book toEntity(BookDto dto, Author author) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setPublicationYear(dto.getPublicationYear());
        book.setIsbn(dto.getIsbn());

        if (dto.getCategory() != null) {
            book.setCategory(BookCategory.valueOf(dto.getCategory()));
        }

        book.setAuthor(author);

        return book;
    }


    public static void updateEntity(Book book, BookDto dto, Author author) {
        book.setTitle(dto.getTitle());
        book.setPublicationYear(dto.getPublicationYear());
        book.setIsbn(dto.getIsbn());

        if (dto.getCategory() != null) {
            book.setCategory(BookCategory.valueOf(dto.getCategory()));
        }

        book.setAuthor(author);
    }


}
