package com.streaming.validator;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * RegexValidator - Input validation using Regular Expressions.
 *
 * Validates:
 * - Email addresses (with domain-specific support)
 * - Phone numbers (+1 followed by 10 digits)
 * - Price formats
 * - Video quality specifications
 * - General patterns
 *
 * @author Naga Sai Bharath Potla - Group 14
 */
public class RegexValidator {

    // ─── Compiled Patterns ────────────────────────────────────────────────────

    /** Email: standard format with supported domains */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    /** Email: domain-specific (gmail, yahoo, outlook) */
    private static final Pattern EMAIL_DOMAIN_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@(gmail\\.com|yahoo\\.com|outlook\\.com)$"
    );

    /** Phone: +1 followed by 10 digits (various formats) */
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?1?[-. ]?\\(?\\d{3}\\)?[-. ]?\\d{3}[-. ]?\\d{4}$"
    );

    /** Price: optional $ then digits with optional decimal */
    private static final Pattern PRICE_PATTERN = Pattern.compile(
            "^\\$?\\d+(\\.\\d{1,2})?$"
    );

    /** Video quality: 4K, 1080p, 720p, HD, UHD, HDR etc. */
    private static final Pattern QUALITY_PATTERN = Pattern.compile(
            "^(4K|1080p?|720p?|480p?|HD|UHD|FHD|HDR|SDR|SD)(\\s*(UHD|HDR|&|and|,|HD|Full)?\\s*(HDR|UHD|HD)?)*$",
            Pattern.CASE_INSENSITIVE
    );

    /** Postal code (Canadian format) */
    private static final Pattern POSTAL_CODE_PATTERN = Pattern.compile(
            "^[A-Za-z]\\d[A-Za-z][ -]?\\d[A-Za-z]\\d$"
    );

    /** Name: letters, spaces, hyphens only */
    private static final Pattern NAME_PATTERN = Pattern.compile(
            "^[A-Za-z\\s'-]{2,50}$"
    );

    // ─── Validation Methods ───────────────────────────────────────────────────

    /**
     * Validate an email address.
     *
     * @param email email to validate
     * @return true if valid email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate email with domain restriction (gmail, yahoo, outlook).
     *
     * @param email email to validate
     * @return true if valid and from supported domain
     */
    public static boolean isValidEmailDomain(String email) {
        if (email == null || email.isEmpty()) return false;
        return EMAIL_DOMAIN_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate a phone number.
     * Supports: +12267873456, (226)787-3456, 226-787-3456, etc.
     *
     * @param phone phone number to validate
     * @return true if valid phone format
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) return false;
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validate a price string.
     * Supports: $9.99, 9.99, 22, $22.00
     *
     * @param price price to validate
     * @return true if valid price format
     */
    public static boolean isValidPrice(String price) {
        if (price == null || price.isEmpty()) return false;
        return PRICE_PATTERN.matcher(price.trim()).matches();
    }

    /**
     * Validate video quality specification.
     * Supports: 4K, 1080p, 4K UHD & HDR, 1080p Full HD, etc.
     *
     * @param quality quality string to validate
     * @return true if valid quality format
     */
    public static boolean isValidQuality(String quality) {
        if (quality == null || quality.isEmpty()) return false;
        return QUALITY_PATTERN.matcher(quality.trim()).matches();
    }

    /**
     * Validate a Canadian postal code.
     *
     * @param postalCode postal code to validate
     * @return true if valid Canadian postal code
     */
    public static boolean isValidPostalCode(String postalCode) {
        if (postalCode == null || postalCode.isEmpty()) return false;
        return POSTAL_CODE_PATTERN.matcher(postalCode.trim()).matches();
    }

    /**
     * Validate a person's name.
     *
     * @param name name to validate
     * @return true if valid name format
     */
    public static boolean isValidName(String name) {
        if (name == null || name.isEmpty()) return false;
        return NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validate input against a custom regex pattern.
     *
     * @param input   input to validate
     * @param pattern regex pattern string
     * @return true if input matches pattern
     */
    public static boolean matchesPattern(String input, String pattern) {
        if (input == null || pattern == null) return false;
        return Pattern.compile(pattern).matcher(input).matches();
    }

    /**
     * Find all pattern matches in a text.
     *
     * @param text    text to search
     * @param pattern regex pattern to find
     * @return array of matched strings
     */
    public static String[] findPatterns(String text, String pattern) {
        if (text == null || pattern == null) return new String[0];
        Matcher m = Pattern.compile(pattern).matcher(text);
        java.util.List<String> matches = new java.util.ArrayList<>();
        while (m.find()) {
            matches.add(m.group());
        }
        return matches.toArray(new String[0]);
    }

    /**
     * Get validation error message for email.
     *
     * @param email email to validate
     * @return error message or empty string if valid
     */
    public static String getEmailError(String email) {
        if (email == null || email.isEmpty()) return "Email cannot be empty.";
        if (!isValidEmail(email)) return "Invalid email format. Use: user@domain.com";
        return "";
    }

    /**
     * Get validation error message for phone.
     *
     * @param phone phone to validate
     * @return error message or empty string if valid
     */
    public static String getPhoneError(String phone) {
        if (phone == null || phone.isEmpty()) return "Phone cannot be empty.";
        if (!isValidPhone(phone)) return "Invalid phone. Use format: +12267873456";
        return "";
    }
}
