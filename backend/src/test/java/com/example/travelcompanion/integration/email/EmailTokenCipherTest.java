package com.example.travelcompanion.integration.email;

import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;

class EmailTokenCipherTest {
    private final String key = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void encryptsAndDecryptsRefreshToken() {
        EmailTokenCipher cipher = new EmailTokenCipher(key);
        String encrypted = cipher.encrypt("sample-refresh-token");
        assertNotEquals("sample-refresh-token", encrypted);
        assertEquals("sample-refresh-token", cipher.decrypt(encrypted));
    }

    @Test
    void rejectsEncryptionKeyWithWrongLength() {
        EmailTokenCipher cipher = new EmailTokenCipher(Base64.getEncoder().encodeToString(new byte[16]));
        assertThrows(IllegalStateException.class, () -> cipher.encrypt("sample-refresh-token"));
    }
}
