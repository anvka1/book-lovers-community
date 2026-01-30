package pl.booklovers.bookloverscommunity.mapper;

import pl.booklovers.bookloverscommunity.dto.UserBookDto;
import pl.booklovers.bookloverscommunity.entity.Book;
import pl.booklovers.bookloverscommunity.entity.Bookshelf;
import pl.booklovers.bookloverscommunity.entity.UserBook;

public class UserBookMapper {

    public static UserBookDto toDto(UserBook entity) {
        UserBookDto dto = new UserBookDto();
        dto.setId(entity.getId());
        dto.setBookId(entity.getBook().getId());
        dto.setBookTitle(entity.getBook().getTitle());
        dto.setBookAuthor(entity.getBook().getAuthor().getName());
        if (entity.getBookshelf() != null) {
            dto.setBookshelfId(entity.getBookshelf().getId());
            dto.setBookshelfName(entity.getBookshelf().getName());
        }

        return dto;
    }


    public static UserBook toEntity(Book book, Bookshelf shelf) {
        UserBook entity = new UserBook();
        entity.setBook(book);
        entity.setBookshelf(shelf);
        return entity;
    }
}
