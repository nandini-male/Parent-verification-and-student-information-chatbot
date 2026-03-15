package com.university.parentportalchatbot;

import com.university.parentportalchatbot.config.WhatsAppProperties;
import com.university.parentportalchatbot.config.ChatbotProperties;
import com.university.parentportalchatbot.config.JwtProperties;
import com.university.parentportalchatbot.config.SmsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
    WhatsAppProperties.class,
    JwtProperties.class,
    ChatbotProperties.class,
    SmsProperties.class
})
public class ParentPortalChatbotApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParentPortalChatbotApplication.class, args);
    }
}
