package kz.iitu.springlab.review;

import org.slf4j.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews/moderation")
public class ModerationController {

    private static final Logger log =
        LoggerFactory.getLogger(ModerationController.class);

    private final ReviewModerationService service;

    public ModerationController(
            ReviewModerationService service) {
        this.service = service;
    }

    @PostMapping("/{id}/{mode}")
    public Map<String, Object> moderate(
            @PathVariable Long id,
            @PathVariable String mode) {

        long start = System.nanoTime();

        String thread = Thread.currentThread().getName();

        log.info("CALLER: mode={}, thread={}", mode, thread);

        switch (mode) {
            case "sync" -> service.moderateSync(id);
            case "async" -> service.moderate(id);
            case "self" -> service.selfInvocation(id);
            default -> throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Unknown mode");
        }

        return Map.of(
            "mode", mode,
            "reviewId", id,
            "callerThread", thread,
            "elapsedMs", (System.nanoTime() - start) / 1000000
        );
    }
}
