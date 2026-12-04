package kz.iitu.springlab.review;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/reviews/books/{bookId}")
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReviewDto> list(@PathVariable Long bookId) {
        return service.forBook(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto create(
            @PathVariable Long bookId,
            @Valid @RequestBody ReviewRequest request) {
        return service.create(
            bookId, request.content(), request.rating());
    }

    @PutMapping("/{id}")
    public ReviewDto update(
            @PathVariable Long bookId,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        return service.update(
            bookId, id, request.content(), request.rating());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long bookId,
            @PathVariable Long id) {
        service.delete(bookId, id);
    }
}
