package kz.iitu.springlab.review;

import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class WeeklyReviewDigest {

    private static final Logger log =
        LoggerFactory.getLogger(WeeklyReviewDigest.class);

    private final ReviewRepository repository;

    public WeeklyReviewDigest(ReviewRepository repository) {
        this.repository = repository;
    }

    @Scheduled(
        cron = "${lab13.digest.cron:0 0 9 * * MON}",
        zone = "Asia/Almaty"
    )
    public void weeklyDigest() {

        long count = repository.countByCreatedAtAfter(
            Instant.now().minus(7, ChronoUnit.DAYS));

        log.info("WEEKLY DIGEST: reviews={}, thread={}",
            count, Thread.currentThread().getName());
    }
}
