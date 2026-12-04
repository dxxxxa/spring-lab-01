# Laboratory Work 13 - Performance Evidence

Student: Arman Tolendinov
Group: IT1-2408IS
Variant: 7
Date: 04.12.2026

## Environment

- Java 25
- Spring Boot 4.1.1
- PostgreSQL 16.15
- Docker 29.10.1
- oha 1.17.0
- Available processors: 12
- Request delay: 300 ms
- Tomcat platform threads: 25
- Default Reactor event-loop workers: 12 (estimated)
- Default boundedElastic capacity: 120 (estimated)

## Measurement Conditions

Warm-up: 500 requests, concurrency 50.
Measurement: 2000 requests, concurrency 200.
The same Docker-based oha generator was used for all runs.

## Task 1 - Caffeine Cache

ReviewService.forBook caches a list of ReviewDto objects.
Maximum cache size: 500 entries.
Expiration: 10 minutes.

Actuator returned HTTP 200 and confirmed Caffeine.
Initial statistics: 1 cache hit and 1 cache miss.
Updating the review evicted the cached entry.
The next GET returned updated data and executed SQL.

## Task 2 - Asynchronous Moderation

| Mode | Controller time (ms) | HTTP time (ms) |
|------|---------------------|----------------|
| Synchronous | 2004 | 2127.137 |
| Asynchronous | 2 | 84.128 |
| Self-invocation | 2002 | 2102.237 |

Async execution used the async-1 thread.
Synchronous and self-invocation calls used HTTP threads.

Executor configuration:
Core size: 4
Maximum size: 8
Queue capacity: 50

## Task 3 - Scheduling

Weekly review digest:
Cron: 0 0 9 * * MON
Zone: Asia/Almaty
Thread prefix: sched-

A temporary 15-second cron override was used
for demonstration. The logs confirmed execution
on sched-1.

## Task 4 and 5 - Performance Measurements

Theoretical platform-thread ceiling:

25 / 0.3 = 83.33 requests per second.

| Configuration | Concurrency | Req/s | p50 ms | p99 ms | Errors |
|---------------|-------------|-------|--------|--------|--------|
| MVC platform threads | 200 | 81.9423 | 2428.40 | 2477.70 | 0 |
| MVC virtual threads | 200 | 643.7573 | 303.8024 | 363.3636 | 0 |
| WebFlux Mono.delay | 200 | 631.1474 | 307.7004 | 377.2961 | 0 |
| WebFlux blocking | 200 | 39.6807 | 4523.10 | 26253.60 | 0 |
| WebFlux boundedElastic | 200 | 348.6631 | 598.40 | 1499.20 | 0 |

Total measured requests: 10000
Successful requests: 10000
Errors: 0

## Analysis Using Little's Law

1. Platform threads achieved 81.94 requests per second,
   close to the theoretical ceiling of 25 / 0.3 = 83.33.

2. Virtual threads achieved 643.76 requests per second
   because sleeping virtual threads release their carrier
   threads, approaching the workload ceiling of 200 / 0.3.

3. Mono.delay achieved 631.15 requests per second because
   waiting does not occupy an event-loop worker.

4. Blocking WebFlux achieved only 39.68 requests per
   second, consistent with the estimated event-loop
   capacity of 12 / 0.3 = 40 requests per second.

5. boundedElastic improved throughput to 348.66 requests
   per second, but its estimated capacity of 120 workers,
   queueing and scheduling overhead prevented it from
   reaching the non-blocking throughput.

## Thread Evidence

Platform: http-nio-8080-exec
Virtual: VirtualThread / tomcat-handler
WebFlux non-blocking: parallel-1
WebFlux blocking: reactor-http-nio-4
WebFlux fixed: boundedElastic-1

## Reproduction

The catalogue uses port 8080.
The reactive-demo application uses port 8081.

Raw measurements are available in:
- platform-threads.txt
- virtual-threads.txt
- webflux-slow.txt
- webflux-blocking.txt
- webflux-fixed.txt

## Repository Baseline

The existing catalogue lab10 branch was used because
lab11 and lab12 branches were unavailable.
The separate laboratory 12 testing project was not
the catalogue baseline.

All 12 existing catalogue tests passed.

## Conclusion

Virtual threads are the preferred approach for this
catalogue because it already uses blocking Spring MVC,
JPA and JDBC. Caffeine reduces unnecessary database
queries, and asynchronous execution moves slow tasks
away from request threads.

WebFlux is useful for non-blocking workloads, but moving
the existing catalogue to WebFlux would require broader
changes to its persistence architecture.

