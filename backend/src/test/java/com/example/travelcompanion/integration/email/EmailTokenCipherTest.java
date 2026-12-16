package com.example.travelcompanion.integration.email;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class EmailTokenCipherTest {
    private final String key = Base64.getEncoder().encodeToString(new byte[32]);

    private EmailTokenCipher cipherFor(String configuredKey) {
        EmailIntegrationProperties properties = new EmailIntegrationProperties();
        properties.setTokenEncryptionKey(configuredKey);
        return new EmailTokenCipher(properties);
    }

    @Test
    void encryptsAndDecryptsRefreshToken() {
        EmailTokenCipher cipher = cipherFor(key);
        String encrypted = cipher.encrypt("sample-refresh-token");
        assertNotEquals("sample-refresh-token", encrypted);
        assertEquals("sample-refresh-token", cipher.decrypt(encrypted));
    }

    @Test
    void rejectsEncryptionKeyWithWrongLength() {
        EmailTokenCipher cipher = cipherFor(Base64.getEncoder().encodeToString(new byte[16]));
        assertThrows(IllegalStateException.class, () -> cipher.encrypt("sample-refresh-token"));
    }

    @Test
    void rejectsMissingEncryptionKey() {
        EmailTokenCipher cipher = cipherFor("");
        assertThrows(IllegalStateException.class, () -> cipher.encrypt("sample-refresh-token"));
    }
}
