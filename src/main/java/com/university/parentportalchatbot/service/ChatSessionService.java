package com.university.parentportalchatbot.service;

import com.university.parentportalchatbot.config.ChatbotProperties;
import com.university.parentportalchatbot.model.ChatSession;
import com.university.parentportalchatbot.model.SessionState;
import com.university.parentportalchatbot.repository.ChatSessionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;

@Service
public class ChatSessionService {

    private static final int MAX_OTP_ATTEMPTS = 3;

    private final ChatSessionRepository chatSessionRepository;
    private final ChatbotProperties chatbotProperties;
    private final OtpService otpService;

    public ChatSessionService(ChatSessionRepository chatSessionRepository, ChatbotProperties chatbotProperties,
            OtpService otpService) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatbotProperties = chatbotProperties;
        this.otpService = otpService;
    }

    public ChatSession getOrCreate(String parentPhone) {
        return chatSessionRepository.findByParentPhone(parentPhone)
                .orElseGet(() -> {
                    ChatSession session = new ChatSession();
                    session.setParentPhone(parentPhone);
                    session.setSessionState(SessionState.NEW);
                    session.setLastInteraction(Instant.now());
                    return chatSessionRepository.save(session);
                });
    }

    public ChatSession save(ChatSession session) {
        session.setLastInteraction(Instant.now());
        return chatSessionRepository.save(session);
    }

    public void moveToStudentIdState(ChatSession session) {
        session.setSessionState(SessionState.WAITING_STUDENT_ID);
        session.setPendingOtp(null);
        session.setOtpExpiry(null);
        session.setJwtToken(null);
        session.setStudentRegistrationNumber(null);
            session.setOtpAttempts(0);
        save(session);
    }

    public void startOtp(ChatSession session, String registrationNumber, String otp) {
        session.setSessionState(SessionState.WAITING_OTP);
        session.setStudentRegistrationNumber(registrationNumber);
            session.setPendingOtp(otpService.hashOtp(otp));
        session.setOtpExpiry(Instant.now().plus(chatbotProperties.getOtpExpirationMinutes(), ChronoUnit.MINUTES));
            session.setOtpAttempts(0);
        save(session);
    }

    public boolean isOtpValid(ChatSession session, String inputOtp) {
        if (session.getPendingOtp() == null || session.getOtpExpiry() == null) {
            return false;
        }

        if (Instant.now().isAfter(session.getOtpExpiry())) {
            return false;
        }

            return otpService.verifyOtp(inputOtp, session.getPendingOtp());
        }

        /**
         * Increments failed OTP attempts and returns true if the max has been reached.
         */
        public boolean recordFailedAttemptAndCheckLockout(ChatSession session) {
            session.setOtpAttempts(session.getOtpAttempts() + 1);
            save(session);
            return session.getOtpAttempts() >= MAX_OTP_ATTEMPTS;
    }

    public void authenticate(ChatSession session, String jwtToken) {
        session.setSessionState(SessionState.AUTHENTICATED);
        session.setPendingOtp(null);
        session.setOtpExpiry(null);
            session.setOtpAttempts(0);
        session.setJwtToken(jwtToken);
        save(session);
    }

    public void logout(ChatSession session) {
        session.setSessionState(SessionState.NEW);
        session.setStudentRegistrationNumber(null);
        session.setPendingOtp(null);
        session.setOtpExpiry(null);
        session.setJwtToken(null);
            session.setOtpAttempts(0);
        save(session);
    }
}
