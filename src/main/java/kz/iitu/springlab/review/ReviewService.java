package kz.iitu.springlab.review;

import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;

@Service
@CacheConfig(cacheNames = "reviews")
public class ReviewService {

    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    @Cacheable(key = "#bookId")
    @Transactional(readOnly = true)
    public List<ReviewDto> forBook(Long bookId) {
        return repository.findByBookIdOrderByIdAsc(bookId)
            .stream()
            .map(ReviewDto::from)
            .toList();
    }

    @CacheEvict(key = "#bookId")
    @Transactional
    public ReviewDto create(
            Long bookId, String content, int rating) {

        return ReviewDto.from(repository.save(
            new Review(bookId, content, rating)));
    }

    @CacheEvict(key = "#bookId")
    @Transactional
    public ReviewDto update(
            Long bookId, Long id,
            String content, int rating) {

        Review review = findReview(bookId, id);

        review.update(content, rating);

        return ReviewDto.from(repository.save(review));
    }

    @CacheEvict(key = "#bookId")
    @Transactional
    public void delete(Long bookId, Long id) {
        repository.delete(findReview(bookId, id));
    }

    private Review findReview(Long bookId, Long id) {
        return repository.findById(id)
            .filter(r -> r.getBookId().equals(bookId))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Review not found"));
    }
}
