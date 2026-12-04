
package kz.iitu.springlab.catalog;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final TagRepository tagRepository;
    private final BookRepository bookRepository;

    public DataInitializer(
            AuthorRepository authorRepository,
            TagRepository tagRepository,
            BookRepository bookRepository
    ) {
        this.authorRepository = authorRepository;
        this.tagRepository = tagRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(String... args) {

        // Avoid inserting duplicate data
        if (bookRepository.count() > 0) {
            return;
        }

        // Create four tags
        Tag classic = new Tag("Classic");
        Tag dystopia = new Tag("Dystopia");
        Tag fantasy = new Tag("Fantasy");
        Tag science = new Tag("Science");

        tagRepository.saveAll(
                List.of(classic, dystopia, fantasy, science)
        );

        // Create three authors
        Author orwell = new Author("George Orwell", "United Kingdom");
        Author tolkien = new Author("J.R.R. Tolkien", "United Kingdom");
        Author asimov = new Author("Isaac Asimov", "United States");

        // George Orwell: three books
        Book book1 = new Book("1984", Genre.NOVEL, 1949);
        book1.addTag(classic);
        book1.addTag(dystopia);
        orwell.addBook(book1);

        Book book2 = new Book("Animal Farm", Genre.NOVEL, 1945);
        book2.addTag(classic);
        book2.addTag(dystopia);
        orwell.addBook(book2);

        Book book3 = new Book(
                "Homage to Catalonia",
                Genre.HISTORY,
                1938
        );
        book3.addTag(classic);
        orwell.addBook(book3);

        // J.R.R. Tolkien: three books
        Book book4 = new Book(
                "The Hobbit",
                Genre.FANTASY,
                1937
        );
        book4.addTag(fantasy);
        tolkien.addBook(book4);

        Book book5 = new Book(
                "The Fellowship of the Ring",
                Genre.FANTASY,
                1954
        );
      book5.addTag(fantasy);
      book5.addTag(classic);
      tolkien.addBook(book5);

        Book book6 = new Book(
                "The Two Towers",
                Genre.FANTASY,
                1954
        );
        book6.addTag(fantasy);
        tolkien.addBook(book6);

        // Isaac Asimov: two books
        Book book7 = new Book(
                "Foundation",
                Genre.SCIENCE,
                1951
        );
        book7.addTag(science);
        asimov.addBook(book7);

        Book book8 = new Book(
                "I, Robot",
                Genre.SCIENCE,
                1950
        );
        book8.addTag(science);
        asimov.addBook(book8);

        // Save authors and their books
        authorRepository.saveAll(
                List.of(orwell, tolkien, asimov)
        );

        System.out.println("Database initialized successfully.");
    }
}
