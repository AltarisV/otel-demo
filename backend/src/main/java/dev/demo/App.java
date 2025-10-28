package dev.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "http://localhost:5173") // Vite default
public class App {

    @GetMapping("/hello")
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("hello from backend");
    }

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
