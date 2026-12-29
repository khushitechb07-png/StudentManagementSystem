package com.sms.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Utility class for server-side input validation and sanitization.
 * Always validate user input on the server side (client-side JS can be bypassed).
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Accepts 10 to 15 digits (optional leading +)
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^\\+?[0-9]{10,15}$");

    // Alphanumeric with optional hyphens/underscores, 3 to 20 chars
    private static final Pattern ROLL_NUMBER_PATTERN =
        Pattern.compile("^[A-Za-z0-9_-]{3,20}$");

    // Course code e.g. CS101, BCA-202, MCA2026
    private static final Pattern COURSE_CODE_PATTERN =
        Pattern.compile("^[A-Za-z0-9_-]{2,20}$");

    private static final Pattern USERNAME_PATTERN =
        Pattern.compile("^[A-Za-z0-9_.-]{3,30}$");

    private static final Set<String> VALID_GENDERS =
        new HashSet<>(Arrays.asList("Male", "Female", "Other"));

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return (value == null) ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && email.length() <= 100 && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (isBlank(phone)) {
            return false;
        }
        String normalized = phone.trim().replaceAll("[\\s-]", "");
        return PHONE_PATTERN.matcher(normalized).matches();
    }

    public static String normalizePhone(String phone) {
        return trim(phone).replaceAll("[\\s-]", "");
    }

    public static boolean isValidRollNumber(String rollNumber) {
        return !isBlank(rollNumber) && ROLL_NUMBER_PATTERN.matcher(rollNumber.trim()).matches();
    }

    public static boolean isValidCourseCode(String courseCode) {
        return !isBlank(courseCode) && COURSE_CODE_PATTERN.matcher(courseCode.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return !isBlank(username) && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidGender(String gender) {
        return !isBlank(gender) && VALID_GENDERS.contains(gender.trim());
    }

    /**
     * Parses a positive integer ID safely without throwing uncaught exceptions.
     *
     * @param value string value from request parameter
     * @return positive integer, or -1 if invalid
     */
    public static int parsePositiveInt(String value) {
        if (isBlank(value)) {
            return -1;
        }
        try {
            int num = Integer.parseInt(value.trim());
            return (num > 0) ? num : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Escapes HTML special characters to protect against Cross-Site Scripting (XSS).
     * Useful in addition to JSTL &lt;c:out&gt;.
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
