package com.university.parentportalchatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chatbot")
public class ChatbotProperties {

    private long otpExpirationMinutes = 5;
    private String adminContact;
    private String advisorContact;
    private String facultyContact;

    public long getOtpExpirationMinutes() {
        return otpExpirationMinutes;
    }

    public void setOtpExpirationMinutes(long otpExpirationMinutes) {
        this.otpExpirationMinutes = otpExpirationMinutes;
    }

    public String getAdminContact() {
        return adminContact;
    }

    public void setAdminContact(String adminContact) {
        this.adminContact = adminContact;
    }

    public String getAdvisorContact() {
        return advisorContact;
    }

    public void setAdvisorContact(String advisorContact) {
        this.advisorContact = advisorContact;
    }

    public String getFacultyContact() {
        return facultyContact;
    }

    public void setFacultyContact(String facultyContact) {
        this.facultyContact = facultyContact;
    }
}
