package com.sms.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Utility class for secure password hashing and verification using salted SHA-256.
 *
 * Stored format: <saltHex>:<hashHex>
 * Example: a1b2c3...:<64-char SHA-256 hex>
 *
 * Using a random salt prevents rainbow-table attacks, and MessageDigest.isEqual()
 * prevents timing side-channel attacks.
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH_BYTES = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /**
     * Generates a salted SHA-256 hash for a plain-text password.
     *
     * @param plainPassword plain-text password entered by the user
     * @return formatted string saltHex:hashHex
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }
        byte[] salt = new byte[SALT_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = computeHash(salt, plainPassword);
        return bytesToHex(salt) + ":" + bytesToHex(hash);
    }

    /**
     * Verifies a plain-text password against a stored saltHex:hashHex string.
     *
     * @param plainPassword password entered on the login form
     * @param storedValue   hashed password fetched from the database
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String storedValue) {
        if (plainPassword == null || storedValue == null) {
            return false;
        }
        String[] parts = storedValue.split(":");
        if (parts.length != 2) {
            return false;
        }
        try {
            byte[] salt = hexToBytes(parts[0]);
            byte[] expectedHash = hexToBytes(parts[1]);
            byte[] actualHash = computeHash(salt, plainPassword);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] computeHash(byte[] salt, String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            digest.update(salt);
            return digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available in this JVM.", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        if (hex == null || hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Invalid hexadecimal string.");
        }
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            int high = Character.digit(hex.charAt(i), 16);
            int low = Character.digit(hex.charAt(i + 1), 16);
            if (high == -1 || low == -1) {
                throw new IllegalArgumentException("Invalid hex character.");
            }
            bytes[i / 2] = (byte) ((high << 4) + low);
        }
        return bytes;
    }

    /**
     * Helper main method so you can easily generate a salted hash for a new admin password.
     * Run this class in Eclipse (Run As -> Java Application).
     */
    public static void main(String[] args) {
        String password = (args.length > 0) ? args[0] : "admin123";
        System.out.println("Plain password : " + password);
        System.out.println("Hashed password: " + hashPassword(password));
    }
}
