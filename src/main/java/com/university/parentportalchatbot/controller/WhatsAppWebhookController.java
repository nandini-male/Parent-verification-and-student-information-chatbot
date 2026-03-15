package com.university.parentportalchatbot.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.university.parentportalchatbot.config.WhatsAppProperties;
import com.university.parentportalchatbot.service.ChatbotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook")
public class WhatsAppWebhookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(WhatsAppWebhookController.class);

    private final WhatsAppProperties whatsAppProperties;
    private final ChatbotService chatbotService;

    public WhatsAppWebhookController(WhatsAppProperties whatsAppProperties, ChatbotService chatbotService) {
        this.whatsAppProperties = whatsAppProperties;
        this.chatbotService = chatbotService;
    }

    @GetMapping
    public ResponseEntity<String> verifyWebhook(
            @RequestParam(name = "hub.mode") String mode,
            @RequestParam(name = "hub.verify_token") String verifyToken,
            @RequestParam(name = "hub.challenge") String challenge) {

        if ("subscribe".equalsIgnoreCase(mode) && whatsAppProperties.getVerifyToken().equals(verifyToken)) {
            LOGGER.info("Webhook verified successfully.");
            return ResponseEntity.ok(challenge);
        }

        LOGGER.warn("Webhook verification failed.");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Verification failed");
    }

    @PostMapping
    public ResponseEntity<String> receiveMessage(@RequestBody JsonNode payload) {
        LOGGER.info("Incoming WhatsApp webhook event received.");
        try {
            chatbotService.handleIncomingPayload(payload);
        } catch (Exception ex) {
            LOGGER.error("Webhook event processing failed: {}", ex.getMessage(), ex);
        }
        return ResponseEntity.ok("EVENT_RECEIVED");
    }
}
