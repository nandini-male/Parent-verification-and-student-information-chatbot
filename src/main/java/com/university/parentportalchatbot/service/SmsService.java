package com.university.parentportalchatbot.service;

import com.university.parentportalchatbot.config.SmsProperties;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class SmsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmsService.class);

    private final RestTemplate restTemplate;
    private final SmsProperties smsProperties;

    public SmsService(RestTemplate restTemplate, SmsProperties smsProperties) {
        this.restTemplate = restTemplate;
        this.smsProperties = smsProperties;
    }

    public boolean sendOtp(String toPhoneNumber, String otp, long expiryMinutes) {
        if (!smsProperties.isEnabled()) {
            LOGGER.warn("SMS provider is disabled. Cannot deliver OTP over SMS.");
            return false;
        }

        if (isBlank(smsProperties.getAccountSid()) || isBlank(smsProperties.getAuthToken())
                || isBlank(smsProperties.getFromNumber())) {
            LOGGER.error("SMS is enabled but Twilio credentials are missing. Check sms.* properties.");
            return false;
        }

        String normalizedTo = toE164(toPhoneNumber);
        String from = toE164(smsProperties.getFromNumber());
        String url = smsProperties.getApiBaseUrl() + "/2010-04-01/Accounts/"
                + smsProperties.getAccountSid() + "/Messages.json";
        String body = "Vignan Parent Portal OTP: " + otp + ". Expires in " + expiryMinutes + " minutes.";

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("From", from);
        formData.add("To", normalizedTo);
        formData.add("Body", body);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(smsProperties.getAccountSid(), smsProperties.getAuthToken());

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    new HttpEntity<>(formData, headers),
                    String.class);

            boolean success = response.getStatusCode().is2xxSuccessful();
            if (success) {
                LOGGER.info("OTP SMS sent to {}", maskPhone(normalizedTo));
            } else {
                LOGGER.error("Failed to send OTP SMS. Status: {}", response.getStatusCode());
            }
            return success;
        } catch (HttpStatusCodeException ex) {
            LOGGER.error("Twilio SMS API error. Status: {}, Response: {}",
                    ex.getStatusCode(), ex.getResponseBodyAsString());
            return false;
        } catch (Exception ex) {
            LOGGER.error("Unexpected error while sending OTP SMS", ex);
            return false;
        }
    }

    private String toE164(String phone) {
        String digits = Objects.toString(phone, "").replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return phone;
        }
        if (digits.length() == 10) {
            return "+91" + digits;
        }
        return "+" + digits;
    }

    private String maskPhone(String phone) {
        String digits = Objects.toString(phone, "").replaceAll("[^0-9]", "");
        if (digits.length() <= 4) {
            return "****";
        }
        return "****" + digits.substring(digits.length() - 4);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
