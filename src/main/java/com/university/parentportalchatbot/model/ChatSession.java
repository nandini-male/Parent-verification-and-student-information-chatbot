package com.university.parentportalchatbot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "chat_sessions")
public class ChatSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "parent_phone", nullable = false, unique = true)
    private String parentPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_state", nullable = false)
    private SessionState sessionState = SessionState.NEW;

    @Column(name = "student_registration_number")
    private String studentRegistrationNumber;

    @Column(name = "pending_otp")
    private String pendingOtp;

    @Column(name = "otp_expiry")
    private Instant otpExpiry;

    @Column(name = "jwt_token", length = 1200)
    private String jwtToken;

    @Column(name = "last_interaction")
    private Instant lastInteraction;

    @Column(name = "otp_attempts", nullable = false)
    private int otpAttempts = 0;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public SessionState getSessionState() {
        return sessionState;
    }

    public void setSessionState(SessionState sessionState) {
        this.sessionState = sessionState;
    }

    public String getStudentRegistrationNumber() {
        return studentRegistrationNumber;
    }

    public void setStudentRegistrationNumber(String studentRegistrationNumber) {
        this.studentRegistrationNumber = studentRegistrationNumber;
    }

    public String getPendingOtp() {
        return pendingOtp;
    }

    public void setPendingOtp(String pendingOtp) {
        this.pendingOtp = pendingOtp;
    }

    public Instant getOtpExpiry() {
        return otpExpiry;
    }

    public void setOtpExpiry(Instant otpExpiry) {
        this.otpExpiry = otpExpiry;
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    public Instant getLastInteraction() {
        return lastInteraction;
    }

    public void setLastInteraction(Instant lastInteraction) {
        this.lastInteraction = lastInteraction;
    }

    public int getOtpAttempts() {
        return otpAttempts;
    }

    public void setOtpAttempts(int otpAttempts) {
        this.otpAttempts = otpAttempts;
    }
}
