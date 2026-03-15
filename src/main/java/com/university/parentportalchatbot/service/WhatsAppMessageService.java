package com.university.parentportalchatbot.service;

import com.university.parentportalchatbot.config.WhatsAppProperties;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class WhatsAppMessageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WhatsAppMessageService.class);

    private final RestTemplate restTemplate;
    private final WhatsAppProperties properties;

    public WhatsAppMessageService(RestTemplate restTemplate, WhatsAppProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public void sendTextMessage(String recipientPhoneNumber, String messageBody) {
        String accessToken = safeTrim(properties.getAccessToken());
        String phoneNumberId = safeTrim(properties.getPhoneNumberId());
        String graphApiVersion = safeTrim(properties.getGraphApiVersion());

        if (isBlank(accessToken) || isBlank(phoneNumberId)) {
            LOGGER.warn("Skipping message send because WHATSAPP_ACCESS_TOKEN or WHATSAPP_PHONE_NUMBER_ID is missing.");
            return;
        }

        String url = String.format(
                "https://graph.facebook.com/%s/%s/messages",
            isBlank(graphApiVersion) ? "v22.0" : graphApiVersion,
            phoneNumberId
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> textObject = new HashMap<>();
        textObject.put("body", messageBody);

        Map<String, Object> payload = new HashMap<>();
        payload.put("messaging_product", "whatsapp");
        payload.put("to", recipientPhoneNumber);
        payload.put("type", "text");
        payload.put("text", textObject);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            LOGGER.info("Sent WhatsApp reply to {} with status {}", recipientPhoneNumber, response.getStatusCode());
        } catch (HttpStatusCodeException ex) {
            LOGGER.error(
                    "Failed to send WhatsApp reply to {}. Status: {}, Response: {}",
                    recipientPhoneNumber,
                    ex.getStatusCode(),
                    ex.getResponseBodyAsString());
        } catch (RestClientException ex) {
            LOGGER.error("Failed to send WhatsApp reply to {}. Reason: {}", recipientPhoneNumber, ex.getMessage());
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String safeTrim(String value) {
        return value == null ? null : value.trim();
    }
}
