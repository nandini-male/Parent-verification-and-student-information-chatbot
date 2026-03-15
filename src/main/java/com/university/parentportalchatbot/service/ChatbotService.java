package com.university.parentportalchatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.university.parentportalchatbot.config.ChatbotProperties;
import com.university.parentportalchatbot.model.ChatSession;
import com.university.parentportalchatbot.model.SessionState;
import com.university.parentportalchatbot.model.Student;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ChatbotService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatbotService.class);

    private static final String WELCOME_MESSAGE = "Welcome to Vignan Parent Portal. Please enter Student ID.";
    private static final String OTP_PROMPT = "Please enter the 6-digit OTP sent to your registered parent mobile number via SMS.";

    private final WhatsAppMessageService whatsAppMessageService;
    private final StudentInfoService studentInfoService;
    private final ChatSessionService chatSessionService;
    private final OtpService otpService;
    private final SmsService smsService;
    private final ChatbotProperties chatbotProperties;
    private final JwtService jwtService;

    public ChatbotService(
            WhatsAppMessageService whatsAppMessageService,
            StudentInfoService studentInfoService,
            ChatSessionService chatSessionService,
            OtpService otpService,
            SmsService smsService,
            ChatbotProperties chatbotProperties,
            JwtService jwtService) {
        this.whatsAppMessageService = whatsAppMessageService;
        this.studentInfoService = studentInfoService;
        this.chatSessionService = chatSessionService;
        this.otpService = otpService;
        this.smsService = smsService;
        this.chatbotProperties = chatbotProperties;
        this.jwtService = jwtService;
    }

    public void handleIncomingPayload(JsonNode payload) {
        JsonNode entries = payload.path("entry");
        for (JsonNode entry : entries) {
            JsonNode changes = entry.path("changes");
            for (JsonNode change : changes) {
                JsonNode messages = change.path("value").path("messages");
                for (JsonNode message : messages) {
                    handleMessage(message);
                }
            }
        }
    }

    private void handleMessage(JsonNode message) {
        String from = message.path("from").asText(null);
        String messageType = message.path("type").asText("");

        if (from == null) {
            LOGGER.warn("Received message without sender phone number.");
            return;
        }

        if (!"text".equalsIgnoreCase(messageType)) {
            LOGGER.info("Ignoring non-text message from {} with type {}", from, messageType);
            return;
        }

        String text = message.path("text").path("body").asText("").trim();
        LOGGER.info("Received text '{}' from {}", text, from);

        ChatSession session = chatSessionService.getOrCreate(from);

        if ("hi".equalsIgnoreCase(text)) {
            chatSessionService.moveToStudentIdState(session);
            whatsAppMessageService.sendTextMessage(from, WELCOME_MESSAGE);
            return;
        }

        switch (session.getSessionState()) {
            case NEW -> whatsAppMessageService.sendTextMessage(from, "Please type Hi to start verification.");
            case WAITING_STUDENT_ID -> handleStudentIdInput(from, text, session);
            case WAITING_OTP -> handleOtpInput(from, text, session);
            case AUTHENTICATED -> handleAuthenticatedCommand(from, text, session);
            default -> whatsAppMessageService.sendTextMessage(from, "Please type Hi to continue.");
        }
    }

    private void handleStudentIdInput(String from, String text, ChatSession session) {
        String registrationNumber = text.toUpperCase();
        Optional<Student> studentOptional = studentInfoService.findStudentByRegistrationNumber(registrationNumber);

        if (studentOptional.isEmpty()) {
            whatsAppMessageService.sendTextMessage(from, "Student ID not found. Please re-enter valid Student ID.");
            return;
        }

        Student student = studentOptional.get();
        if (!studentInfoService.isParentAuthorized(student, from)) {
            whatsAppMessageService.sendTextMessage(from,
                    "Phone number verification failed. Please use the registered parent WhatsApp number.");
            return;
        }

        String otp = otpService.generateOtp();
        chatSessionService.startOtp(session, registrationNumber, otp);

        boolean smsSent = smsService.sendOtp(student.getParentPhone(), otp, chatbotProperties.getOtpExpirationMinutes());
        if (!smsSent) {
            chatSessionService.moveToStudentIdState(session);
            whatsAppMessageService.sendTextMessage(from,
                "We could not send OTP SMS right now. Please try again in a minute.");
            return;
        }

        whatsAppMessageService.sendTextMessage(from,
            "OTP sent via SMS to your registered parent number ending "
                + maskPhone(student.getParentPhone()) + ".\n" + OTP_PROMPT);
    }

    private void handleOtpInput(String from, String text, ChatSession session) {
        String otp = text.replaceAll("[^0-9]", "");
        if (otp.length() != 6) {
            whatsAppMessageService.sendTextMessage(from, "Invalid OTP format. Please enter a 6-digit OTP.");
            return;
        }

        if (!chatSessionService.isOtpValid(session, otp)) {
            boolean locked = chatSessionService.recordFailedAttemptAndCheckLockout(session);
            if (locked) {
                chatSessionService.logout(session);
                whatsAppMessageService.sendTextMessage(from,
                        "Too many incorrect OTP attempts. Your session has been reset for security. Type Hi to start again.");
            } else {
                int remaining = 3 - session.getOtpAttempts();
                whatsAppMessageService.sendTextMessage(from,
                        "Incorrect OTP. " + remaining + " attempt(s) remaining. Please try again or type Hi to restart.");
            }
            return;
        }

        String jwtToken = jwtService.generateToken(from, session.getStudentRegistrationNumber());
        chatSessionService.authenticate(session, jwtToken);

        String menu = "Authentication successful.\n"
                + studentInfoService.helpMenu();

        whatsAppMessageService.sendTextMessage(from, menu);
    }

    private void handleAuthenticatedCommand(String from, String text, ChatSession session) {
        Optional<Student> studentOptional = studentInfoService
                .findStudentByRegistrationNumber(session.getStudentRegistrationNumber());

        if (studentOptional.isEmpty()) {
            chatSessionService.logout(session);
            whatsAppMessageService.sendTextMessage(from, "Student record unavailable. Type Hi to restart session.");
            return;
        }

        Student student = studentOptional.get();
        String command = text.trim().toUpperCase();
        command = switch (command) {
            case "1" -> "ATTENDANCE";
            case "2" -> "STATUS";
            case "3" -> "PERFORMANCE";
            case "4" -> "NOTIFICATIONS";
            case "5" -> "FEES";
            case "6" -> "CONTACTS";
            case "7" -> "INSIGHTS";
            case "8" -> "HELP";
            case "9" -> "LOGOUT";
            default -> command;
        };
        String response;

        switch (command) {
            case "ATTENDANCE" -> response = studentInfoService.attendanceSummary(student);
            case "STATUS" -> response = studentInfoService.academicStatusSummary(student);
            case "PERFORMANCE", "CGPA", "MARKS" -> response = studentInfoService.performanceSummary(student);
            case "NOTIFICATIONS" -> response = studentInfoService.notificationsSummary(student);
            case "FEES" -> response = studentInfoService.feesSummary(student);
            case "CONTACTS" -> response = studentInfoService.contactsSummary();
            case "INSIGHTS" -> response = studentInfoService.insightsSummary(student);
            case "HELP", "MENU" -> response = studentInfoService.helpMenu();
            case "LOGOUT" -> {
                chatSessionService.logout(session);
                response = "You have been logged out securely. Type Hi to start again.";
            }
            default -> response = "Unknown command.\n" + studentInfoService.helpMenu();
        }

        whatsAppMessageService.sendTextMessage(from, response);
    }

    private String maskPhone(String phone) {
        String digits = phone == null ? "" : phone.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) {
            return "****";
        }
        return "****" + digits.substring(digits.length() - 4);
    }
}
