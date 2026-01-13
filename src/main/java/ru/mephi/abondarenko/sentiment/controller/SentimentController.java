package ru.mephi.abondarenko.sentiment.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mephi.abondarenko.sentiment.service.SentimentService;

import java.util.Map;

@RestController
public class SentimentController {

    private final SentimentService service;
    private final Counter requests;

    public SentimentController(SentimentService service, MeterRegistry registry) {
        this.service = service;
        this.requests = Counter.builder("sentiment_requests_total")
                .description("Total requests to sentiment endpoint")
                .register(registry);
    }

    @GetMapping("/api/sentiment")
    public Map<String, String> sentiment(@RequestParam(name = "text", defaultValue = "") String text) {
        requests.increment();
        return Map.of(
                "text", text,
                "sentiment", service.analyze(text)
        );
    }

    @GetMapping("/api/burn")
    public Map<String, Object> burn(@RequestParam(name = "ms", defaultValue = "300") int ms) {
        long end = System.nanoTime() + ms * 1_000_000L;
        long x = 0;
        while (System.nanoTime() < end) {
            x++;
        }
        return Map.of("burn_ms", ms, "ops", x);
    }
}
