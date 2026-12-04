package kz.iitu.reactive;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import java.time.Duration;
import java.util.Map;

@RestController
public class SlowReactiveController {

    @GetMapping("/slow")
    public Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(300))
            .map(t -> Map.of(
                "ok", true,
                "thread", Thread.currentThread().getName()
            ));
    }

    @GetMapping("/blocking")
    public Mono<Map<String, Object>> blocking()
            throws InterruptedException {

        Thread.sleep(300);

        return Mono.just(Map.of(
            "ok", true,
            "thread", Thread.currentThread().getName()
        ));
    }

    @GetMapping("/fixed")
    public Mono<Map<String, Object>> fixed() {

        return Mono.<Map<String, Object>>fromCallable(() -> {
            Thread.sleep(300);

            return Map.of(
                "ok", true,
                "thread", Thread.currentThread().getName()
            );

        }).subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
            "processors",
            Runtime.getRuntime().availableProcessors(),
            "eventLoopDefault",
            Math.max(4, Runtime.getRuntime().availableProcessors()),
            "boundedElasticDefault",
            Runtime.getRuntime().availableProcessors() * 10
        );
    }
}
