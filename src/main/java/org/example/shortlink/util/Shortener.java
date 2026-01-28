package org.example.shortlink.util;

import java.util.UUID;

public class Shortener {
    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = BASE62.length();

    public static String generateShortCode(String url, UUID userId) {
        long hash = (url + userId.toString()).hashCode() & 0x7FFFFFFF; // Positive hash
        StringBuilder sb = new StringBuilder();
        while (hash > 0) {
            sb.append(BASE62.charAt((int) (hash % BASE)));
            hash /= BASE;
        }
        return sb.reverse().toString();
    }
}