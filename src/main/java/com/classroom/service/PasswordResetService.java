package com.classroom.service;

import java.security.SecureRandom;

import org.springframework.stereotype.Service;

/**
 * Creates the six-digit code used by the Forgot Password flow.
 * The code is delivered by email and expires after ten minutes.
 */
@Service
public class PasswordResetService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long VALID_FOR_MILLIS = 10L * 60 * 1000;

    public String generateCode() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }

    public long getExpiryTime() {
        return System.currentTimeMillis() + VALID_FOR_MILLIS;
    }

    public boolean isExpired(long expiryTime) {
        return System.currentTimeMillis() > expiryTime;
    }
}
