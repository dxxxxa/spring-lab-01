package kz.iitu.springlab.review;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    List<Review> findByBookIdOrderByIdAsc(Long bookId);

    long countByCreatedAtAfter(java.time.Instant since);
}

