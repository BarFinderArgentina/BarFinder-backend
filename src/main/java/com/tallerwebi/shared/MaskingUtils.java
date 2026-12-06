package com.tallerwebi.shared;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DevSecOps utility for Anti-PII sanitization and data masking in logs and diagnostic outputs.
 */
public final class MaskingUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b"
    );

    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "\\b(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\b"
    );

    private MaskingUtils() {}

    /**
     * Masks an email address or username identifier (e.g., 'juan.perez@domain.com' -> 'j***z@domain.com').
     */
    public static String maskEmail(String email) {
        if (email == null) {
            return "[EMPTY]";
        }
        String trimmed = email.trim();
        if (trimmed.isEmpty()) {
            return "[EMPTY]";
        }

        // Handle standard emails with '@'
        int atIndex = trimmed.indexOf('@');
        if (atIndex > 0) {
            String local = trimmed.substring(0, atIndex);
            String domain = trimmed.substring(atIndex); // includes '@'
            return maskLocalPart(local) + domain;
        }

        // Handle sanitised Cognito usernames containing '_at_'
        int atPos = trimmed.indexOf("_at_");
        if (atPos > 0) {
            String local = trimmed.substring(0, atPos);
            String domain = trimmed.substring(atPos + 4);
            return maskLocalPart(local) + "_at_" + domain;
        }

        // Fallback for non-email usernames
        return maskLocalPart(trimmed);
    }

    private static String maskLocalPart(String local) {
        int len = local.length();
        if (len <= 1) {
            return "*";
        }
        if (len == 2) {
            return local.charAt(0) + "*";
        }
        return local.charAt(0) + "***" + local.charAt(len - 1);
    }

    /**
     * Masks API keys, tokens or credentials (e.g. 'AKIAIOSFODNN7EXAMPLE' -> 'AKI***LE').
     */
    public static String maskSensitiveKey(String key) {
        if (key == null) {
            return "[EMPTY]";
        }
        String trimmed = key.trim();
        if (trimmed.length() <= 6) {
            return "[PROTECTED]";
        }
        return trimmed.substring(0, 3) + "***" + trimmed.substring(trimmed.length() - 2);
    }

    /**
     * Masks an IP address to preserve privacy while keeping subnet diagnostics (e.g., '192.168.1.50' -> '192.168.***.***').
     */
    public static String maskIp(String ip) {
        if (ip == null || ip.isBlank()) {
            return "[EMPTY]";
        }
        Matcher matcher = IPV4_PATTERN.matcher(ip.trim());
        if (matcher.matches()) {
            return matcher.group(1) + "." + matcher.group(2) + ".***.***";
        }
        // IPv6 or unparseable: truncate/mask suffix
        if (ip.contains(":")) {
            String[] parts = ip.split(":");
            if (parts.length >= 2) {
                return parts[0] + ":" + parts[1] + ":***:***";
            }
        }
        return "[PROTECTED_IP]";
    }

    /**
     * Sanitizes unstructured text (such as exception messages) by masking any embedded email addresses.
     */
    public static String maskPii(String text) {
        if (text == null) {
            return "";
        }
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String masked = maskEmail(matcher.group());
            matcher.appendReplacement(sb, Matcher.quoteReplacement(masked));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
