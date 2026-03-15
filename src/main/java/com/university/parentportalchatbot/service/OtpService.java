package com.university.parentportalchatbot.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Service;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class OtpService {

    private static final int OTP_BOUND = 900000;
    private static final int OTP_BASE = 100000;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateOtp() {
        int otp = OTP_BASE + secureRandom.nextInt(OTP_BOUND);
        return String.valueOf(otp);
    }

    public String hashOtp(String otp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(otp.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public boolean verifyOtp(String inputOtp, String storedHash) {
        if (inputOtp == null || storedHash == null) {
            return false;
        }
        return hashOtp(inputOtp).equals(storedHash);
    }
}
