package com.tallerwebi.shared;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MaskingUtilsTest {

    @Test
    @DisplayName("maskEmail handles null and empty gracefully")
    public void testMaskEmail_NullAndEmpty() {
        assertEquals("[EMPTY]", MaskingUtils.maskEmail(null));
        assertEquals("[EMPTY]", MaskingUtils.maskEmail(""));
        assertEquals("[EMPTY]", MaskingUtils.maskEmail("   "));
    }

    @Test
    @DisplayName("maskEmail masks standard email local part preserving domain")
    public void testMaskEmail_StandardEmail() {
        assertEquals("j***n@domain.com", MaskingUtils.maskEmail("juan@domain.com"));
        assertEquals("a***z@barfinder.com", MaskingUtils.maskEmail("alvarez@barfinder.com"));
        assertEquals("a*@test.com", MaskingUtils.maskEmail("ab@test.com"));
        assertEquals("*@test.com", MaskingUtils.maskEmail("a@test.com"));
    }

    @Test
    @DisplayName("maskEmail masks Cognito sanitized email format (_at_)")
    public void testMaskEmail_CognitoSanitizedFormat() {
        assertEquals("j***n_at_domain.com", MaskingUtils.maskEmail("juan_at_domain.com"));
        assertEquals("t***t_at_barfinder.com", MaskingUtils.maskEmail("test_at_barfinder.com"));
    }

    @Test
    @DisplayName("maskEmail masks plain usernames")
    public void testMaskEmail_PlainUsername() {
        assertEquals("u***1", MaskingUtils.maskEmail("user1"));
        assertEquals("a*", MaskingUtils.maskEmail("ab"));
        assertEquals("*", MaskingUtils.maskEmail("a"));
    }

    @Test
    @DisplayName("maskSensitiveKey protects credentials and tokens")
    public void testMaskSensitiveKey() {
        assertEquals("[EMPTY]", MaskingUtils.maskSensitiveKey(null));
        assertEquals("[PROTECTED]", MaskingUtils.maskSensitiveKey("12345"));
        assertEquals("AKI***LE", MaskingUtils.maskSensitiveKey("AKIAIOSFODNN7EXAMPLE"));
    }

    @Test
    @DisplayName("maskIp masks IPv4 and IPv6 addresses correctly")
    public void testMaskIp() {
        assertEquals("[EMPTY]", MaskingUtils.maskIp(null));
        assertEquals("[EMPTY]", MaskingUtils.maskIp("   "));
        assertEquals("192.168.***.***", MaskingUtils.maskIp("192.168.1.100"));
        assertEquals("10.0.***.***", MaskingUtils.maskIp("10.0.5.2"));
        assertEquals("2001:db8:***:***", MaskingUtils.maskIp("2001:db8:85a3:0000:0000:8a2e:0370:7334"));
    }

    @Test
    @DisplayName("maskPii sanitizes embedded emails in raw exception messages")
    public void testMaskPii_EmbeddedEmails() {
        assertEquals("", MaskingUtils.maskPii(null));

        String rawSqlError = "Duplicate entry 'martin@barfinder.com' for key 'app_user.uk_email'";
        String sanitized = MaskingUtils.maskPii(rawSqlError);

        assertFalse(sanitized.contains("martin@barfinder.com"));
        assertTrue(sanitized.contains("m***n@barfinder.com"));
    }
}
