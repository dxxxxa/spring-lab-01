package kz.iitu.springlab.review;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;

@Service
public class ReviewModerationService {

    private static final Logger log =
        LoggerFactory.getLogger(ReviewModerationService.class);

    private final ReviewRepository repository;

    public ReviewModerationService(
            ReviewRepository repository) {
        this.repository = repository;
    }

    public void moderateSync(Long id) {

        log.info("MODERATION START: id={}, thread={}",
            id, Thread.currentThread().getName());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        }

        repository.findById(id).ifPresentOrElse(
            review -> log.info(
                "MODERATION COMPLETE: id={}, result={}, thread={}",
                id,
                review.getContent().isBlank()
                    ? "REJECTED" : "APPROVED",
                Thread.currentThread().getName()),
            () -> log.warn("Review {} not found", id)
        );
    }

    @Async("reviewExecutor")
    public CompletableFuture<Void> moderate(Long id) {
        moderateSync(id);
        return CompletableFuture.completedFuture(null);
    }

    public void selfInvocation(Long id) {
        this.moderate(id);
    }
}
