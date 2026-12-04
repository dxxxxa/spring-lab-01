
package kz.iitu.springlab.web.dto;

import java.util.List;

import org.springframework.stereotype.Component;

import kz.iitu.springlab.catalog.Author;
import kz.iitu.springlab.catalog.Book;

@Component
public class BookMapper {

    public Book toDomain(BookRequest request) {
        Book book = new Book(
                request.title(),
                request.genre(),
                request.year()
        );

        book.setAuthor(
                new Author(request.author().trim(), null)
        );

        return book;
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor().getName(),
                book.getYear(),
                book.getGenre(),
                book.getCreatedAt()
        );
    }

    public List<BookResponse> toResponseList(List<Book> books) {
        return books.stream()
                .map(this::toResponse)
                .toList();
    }
}
