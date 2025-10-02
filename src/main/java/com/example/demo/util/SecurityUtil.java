package com.example.demo.util;

import org.apache.commons.text.StringEscapeUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Security utility class for input validation and sanitization
 * Follows OWASP guidelines for preventing SQL injection and XSS attacks
 */
@Component
public class SecurityUtil {

    // Regex patterns for validation
    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s-_.,!@#$%^&*()]+$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s\\-']{1,100}$");
    private static final Pattern ORDER_NUMBER_PATTERN = Pattern.compile("^[A-Z0-9\\-]{3,20}$");
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s\\-.,#/]{1,200}$");
    private static final Pattern ZIP_PATTERN = Pattern.compile("^[0-9]{5}(-[0-9]{4})?$");
    private static final Pattern STATE_PATTERN = Pattern.compile("^[A-Z]{2}$");

    /**
     * Validates and sanitizes user name input
     */
    public String validateAndSanitizeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }

        String trimmed = name.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("Name cannot exceed 100 characters");
        }

        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid characters in name. Only letters, spaces, hyphens, and apostrophes are allowed");
        }

        return StringEscapeUtils.escapeHtml4(trimmed);
    }

    /**
     * Validates and sanitizes product name
     */
    public String validateAndSanitizeProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }

        String trimmed = productName.trim();
        if (trimmed.length() > 255) {
            throw new IllegalArgumentException("Product name cannot exceed 255 characters");
        }

        if (!ALPHANUMERIC_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid characters in product name");
        }

        return StringEscapeUtils.escapeHtml4(trimmed);
    }

    /**
     * Validates order number format
     */
    public String validateAndSanitizeOrderNumber(String orderNumber) {
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Order number cannot be null or empty");
        }

        String trimmed = orderNumber.trim().toUpperCase();
        if (!ORDER_NUMBER_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid order number format. Use format: ABC-123 (3-20 characters, letters, numbers, hyphens only)");
        }

        return trimmed;
    }

    /**
     * Validates and sanitizes address fields
     */
    public String validateAndSanitizeAddress(String address, String fieldName) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }

        String trimmed = address.trim();
        if (trimmed.length() > 200) {
            throw new IllegalArgumentException(fieldName + " cannot exceed 200 characters");
        }

        if (!ADDRESS_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid characters in " + fieldName);
        }

        return StringEscapeUtils.escapeHtml4(trimmed);
    }

    /**
     * Validates city name
     */
    public String validateAndSanitizeCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty");
        }

        String trimmed = city.trim();
        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("City name cannot exceed 100 characters");
        }

        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid characters in city name");
        }

        return StringEscapeUtils.escapeHtml4(trimmed);
    }

    /**
     * Validates state code (US format)
     */
    public String validateAndSanitizeState(String state) {
        if (state == null || state.trim().isEmpty()) {
            throw new IllegalArgumentException("State cannot be null or empty");
        }

        String trimmed = state.trim().toUpperCase();
        if (!STATE_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid state format. Use 2-letter state code (e.g., NY, CA)");
        }

        return trimmed;
    }

    /**
     * Validates ZIP code (US format)
     */
    public String validateAndSanitizeZip(String zip) {
        if (zip == null || zip.trim().isEmpty()) {
            throw new IllegalArgumentException("ZIP code cannot be null or empty");
        }

        String trimmed = zip.trim();
        if (!ZIP_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Invalid ZIP code format. Use format: 12345 or 12345-6789");
        }

        return trimmed;
    }

    /**
     * Validates price values
     */
    public BigDecimal validatePrice(BigDecimal price) {
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        BigDecimal maxPrice = new BigDecimal("999999.99");
        if (price.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Price cannot exceed $999,999.99");
        }

        // Round to 2 decimal places
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Validates ID values to prevent injection
     */
    public Long validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }

        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number");
        }

        if (id > Long.MAX_VALUE - 1000) {
            throw new IllegalArgumentException("ID value too large");
        }

        return id;
    }

    /**
     * General purpose string sanitization
     */
    public String sanitizeString(String input) {
        if (input == null) {
            return null;
        }

        return StringEscapeUtils.escapeHtml4(input.trim());
    }
}
