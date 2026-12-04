package kz.iitu.springlab.review;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(nullable = false)
    private int rating;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Review() {}

    public Review(Long bookId, String content, int rating) {
        this.bookId = bookId;
        this.content = content;
        this.rating = rating;
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public String getContent() { return content; }
    public int getRating() { return rating; }
    public Instant getCreatedAt() { return createdAt; }

    public void update(String content, int rating) {
        this.content = content;
        this.rating = rating;
    }
}
