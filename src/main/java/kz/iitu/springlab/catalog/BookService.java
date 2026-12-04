
package kz.iitu.springlab.catalog;

import java.util.List;
import java.util.Optional;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import java.util.ArrayList;

import kz.iitu.springlab.service.DuplicateTitleException;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;
    private final AuthorRepository authorRepository;

    public BookService(
            BookRepository repository,
            AuthorRepository authorRepository
    ) {
        this.repository = repository;
        this.authorRepository = authorRepository;
    }

    public List<Book> findAll(String author) {
        if (author == null || author.isBlank()) {
            return repository.findAll();
        }

        return repository.findByAuthorNameContainingIgnoreCase(author.trim());
    }

    @Transactional(readOnly = true)
    public Optional<Book> findById(long id) {
        return repository.findById(id);
    }

    @Transactional(readOnly = true)
    public Page<Book> find(Genre genre, Pageable pageable) {
        if (genre == null) {
            return repository.findAll(pageable);
        }

        return repository.findByGenre(genre, pageable);
    }

    public Book create(Book book) {
        String title = book.getTitle().trim();
        String authorName = book.getAuthor().getName().trim();

        boolean duplicate =
                repository.existsByTitleIgnoreCaseAndAuthorNameIgnoreCase(
                        title,
                        authorName
                );

        if (duplicate) {
            throw new DuplicateTitleException(title);
        }

        book.setTitle(title);
        book.setAuthor(resolveAuthor(authorName));

        return repository.save(book);
    }

    public Optional<Book> update(long id, Book book) {
        return repository.findById(id).map(existing -> {
            String title = book.getTitle().trim();
            String authorName = book.getAuthor().getName().trim();

            boolean duplicate =
                    repository.existsByTitleIgnoreCaseAndAuthorNameIgnoreCaseAndIdNot(
                            title,
                            authorName,
                            id
                    );

            if (duplicate) {
                throw new DuplicateTitleException(title);
            }

            existing.setTitle(title);
            existing.setAuthor(resolveAuthor(authorName));
            existing.setYear(book.getYear());
            existing.setGenre(book.getGenre());

            return repository.save(existing);
        });
    }

    @org.springframework.cache.annotation.CacheEvict(cacheNames = "reviews", key = "#p0")
    public boolean delete(long id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }

    private Author resolveAuthor(String name) {
        return authorRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> authorRepository.save(
                        new Author(name, null)
                ));
    }
    @Transactional(readOnly = true)
public List<Window<Book>> scrollDemo(boolean keyset) {
    ScrollPosition position = keyset
            ? ScrollPosition.keyset()
            : ScrollPosition.offset();

    List<Window<Book>> windows = new ArrayList<>();

    Window<Book> first = repository.findFirst3ByOrderByIdAsc(position);
    windows.add(first);

    if (first.hasNext()) {
        Window<Book> second = repository.findFirst3ByOrderByIdAsc(
                first.positionAt(first.size() - 1)
        );
        windows.add(second);
    }

    return windows;
}
public int archiveOlderThan(int year) {
    return repository.archiveOlderThan(year);
}
@Transactional(readOnly = true)
public Map<String, Object> queryDemo() {
    Map<String, Object> results = new LinkedHashMap<>();

    results.put("findByGenre",
            repository.findByGenre(Genre.NOVEL)
                    .stream().map(book -> book.getTitle()).toList());

    results.put("findByTitleContainingIgnoreCase",
            repository.findByTitleContainingIgnoreCase("the")
                    .stream().map(book -> book.getTitle()).toList());

    results.put("findByYearBetweenOrderByYearDesc",
            repository.findByYearBetweenOrderByYearDesc(1930, 1950)
                    .stream().map(book -> book.getTitle()).toList());

    results.put("findTop3ByGenreOrderByYearDesc",
            repository.findTop3ByGenreOrderByYearDesc(Genre.FANTASY)
                    .stream().map(book -> book.getTitle()).toList());

    results.put("countByAuthorName",
            repository.countByAuthorName("George Orwell"));

    results.put("jpqlSearch",
            repository.search(Genre.FANTASY, 1950)
                    .stream().map(book -> book.getTitle()).toList());

    return results;
}

}

