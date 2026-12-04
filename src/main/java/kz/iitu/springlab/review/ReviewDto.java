package kz.iitu.springlab.review;

import java.time.Instant;

public record ReviewDto(
    Long id,
    Long bookId,
    String content,
    int rating,
    Instant createdAt
) {
    public static ReviewDto from(Review review) {
        return new ReviewDto(
            review.getId(),
            review.getBookId(),
            review.getContent(),
            review.getRating(),
            review.getCreatedAt()
        );
    }
}
