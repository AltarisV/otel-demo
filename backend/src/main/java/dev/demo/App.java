package dev.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

// OTEL
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "http://localhost:5173") // Vite default
public class App {

    private final Tracer tracer = GlobalOpenTelemetry
            .getTracer("dev.demo.otel-backend");

    @GetMapping("/hello")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("hello from backend");
    }

    // --- Demo: User anlegen + Kafka + Welcome Mail mocken ---
    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request) {

        // Aktueller HTTP-Span kommt vom Java-Agent.
        Span current = Span.current();
        current.setAttribute("demo.user.username", request.username());
        current.setAttribute("demo.user.email", request.email());

        // 1) Fake: Event nach Kafka publishen
        Span kafkaSpan = tracer.spanBuilder("kafka PRODUCE user.created")
                .startSpan();

        try (Scope kafkaScope = kafkaSpan.makeCurrent()) {
            kafkaSpan.setAttribute("messaging.system", "kafka");
            kafkaSpan.setAttribute("messaging.destination", "user-events");
            kafkaSpan.setAttribute("messaging.operation", "publish");
            kafkaSpan.setAttribute("demo.kafka.key", request.username());

            // kleine künstliche „Latenz“
            simulateWork(50);
        } finally {
            kafkaSpan.end();
        }

        // 2) Fake: Welcome Mail versenden
        Span mailSpan = tracer.spanBuilder("send welcome mail")
                .startSpan();

        try (Scope mailScope = mailSpan.makeCurrent()) {
            mailSpan.setAttribute("email.to", request.email());
            mailSpan.setAttribute("email.template", "welcome");
            mailSpan.setAttribute("email.channel", "smtp-demo");

            simulateWork(100);
        } finally {
            mailSpan.end();
        }

        // 3) Antwort zurück ans Frontend
        return ResponseEntity.ok(new UserResponse(
                "User created and welcome mail queued (demo)",
                request.username(),
                request.email()
        ));
    }

    private void simulateWork(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    // --- Simple DTOs für Request/Response ---

    public record UserRequest(String username, String email) {}

    public record UserResponse(String message, String username, String email) {}
}
