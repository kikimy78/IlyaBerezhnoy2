package shortlink.util;

import org.example.shortlink.util.Shortener;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ShortenerTest {

    @Test
    void generateShortCode_generatesNonEmpty() {
        String code = Shortener.generateShortCode("https://example.com", UUID.randomUUID());
        assertFalse(code.isEmpty());
    }

    @Test
    void generateShortCode_uniqueForDifferentUsers() {
        String url = "https://example.com";
        String code1 = Shortener.generateShortCode(url, UUID.randomUUID());
        String code2 = Shortener.generateShortCode(url, UUID.randomUUID());
        assertNotEquals(code1, code2);
    }

    @Test
    void generateShortCode_sameForSameInput() {
        String url = "https://example.com";
        UUID uuid = UUID.randomUUID();
        String code1 = Shortener.generateShortCode(url, uuid);
        String code2 = Shortener.generateShortCode(url, uuid);
        assertEquals(code1, code2);
    }
}