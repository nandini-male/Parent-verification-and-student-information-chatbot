package com.university.parentportalchatbot.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public ResponseEntity<String> home() {
        String body = "Parent Portal Chatbot backend is running.\n\n"
                + "Use these endpoints:\n"
                + "1) Webhook verify (GET): /webhook?hub.mode=subscribe&hub.verify_token=<token>&hub.challenge=123\n"
                + "2) Webhook receive (POST): /webhook\n"
                + "3) Health check (GET): /health";
        return ResponseEntity.ok(body);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }
}
