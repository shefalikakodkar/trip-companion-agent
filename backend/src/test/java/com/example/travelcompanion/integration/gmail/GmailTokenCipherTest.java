package com.example.travelcompanion.integration.gmail;

import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;

class GmailTokenCipherTest {
    private final String key = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void encryptsAndDecryptsRefreshToken() {
        GmailTokenCipher cipher = new GmailTokenCipher(key);
        String encrypted = cipher.encrypt("sample-refresh-token");

        assertNotEquals("sample-refresh-token", encrypted);
        assertEquals("sample-refresh-token", cipher.decrypt(encrypted));
    }

    @Test
    void rejectsEncryptionKeyWithWrongLength() {
        GmailTokenCipher cipher = new GmailTokenCipher(Base64.getEncoder().encodeToString(new byte[16]));
        assertThrows(IllegalStateException.class, () -> cipher.encrypt("sample-refresh-token"));
    }
}
