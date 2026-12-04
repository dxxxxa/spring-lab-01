package kz.iitu.springlab.performance;

import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;
import java.util.Map;

@RestController
@Profile("perf")
public class SlowController {

    @GetMapping("/api/slow")
    public Map<String, Object> slow()
            throws InterruptedException {

        Thread.sleep(300);

        return Map.of(
            "ok", true,
            "thread", Thread.currentThread().toString(),
            "virtual", Thread.currentThread().isVirtual()
        );
    }
}
