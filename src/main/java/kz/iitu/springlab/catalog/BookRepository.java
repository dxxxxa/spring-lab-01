
package kz.iitu.springlab.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Load author together with books
    @EntityGraph(attributePaths = "author")
    @Override
    List<Book> findAll();

    @EntityGraph(attributePaths = "author")
    @Override
    Optional<Book> findById(Long id);

    // 1. Find books by genre
    @EntityGraph(attributePaths = "author")
    List<Book> findByGenre(Genre genre);

    // 2. Search books by title fragment
    @EntityGraph(attributePaths = "author")
    List<Book> findByTitleContainingIgnoreCase(String fragment);

    // 3. Find books between years, newest first
    @EntityGraph(attributePaths = "author")
    List<Book> findByYearBetweenOrderByYearDesc(int from, int to);

    // 4. Find the three newest books of a genre
    @EntityGraph(attributePaths = "author")
    List<Book> findTop3ByGenreOrderByYearDesc(Genre genre);

    // 5. Count books by author's name
    long countByAuthorName(String name);

    // JPQL query: search by genre and minimum year
    @EntityGraph(attributePaths = "author")
    @Query("""
        select b from Book b
        where b.genre = :genre and b.year >= :year
        order by b.title
        """)
    List<Book> search(
        @Param("genre") Genre genre,
        @Param("year") int year
    );

    // JPQL bulk update: archive older books
    @Modifying(clearAutomatically = true)
    @Query("""
        update Book b
        set b.archived = true
        where b.year < :year
        """)
    int archiveOlderThan(@Param("year") int year);

    // Fetch join: load books and authors in one query
    @Query("""
        select b from Book b
        join fetch b.author
        """)
    List<Book> findAllWithAuthor();

    // Pagination without genre filter
    @EntityGraph(attributePaths = "author")
    @Override
    Page<Book> findAll(Pageable pageable);

    // Pagination by genre
    @EntityGraph(attributePaths = "author")
    Page<Book> findByGenre(Genre genre, Pageable pageable);

    // Search books by author's name
    @EntityGraph(attributePaths = "author")
    List<Book> findByAuthorNameContainingIgnoreCase(String name);

    // Check duplicate book title and author
    boolean existsByTitleIgnoreCaseAndAuthorNameIgnoreCase(
        String title,
        String authorName
    );

    // Check duplicate while excluding current book
    boolean existsByTitleIgnoreCaseAndAuthorNameIgnoreCaseAndIdNot(
        String title,
        String authorName,
        Long id
    );
        @EntityGraph(attributePaths = "author")
Window<Book> findFirst3ByOrderByIdAsc(ScrollPosition position);

}
