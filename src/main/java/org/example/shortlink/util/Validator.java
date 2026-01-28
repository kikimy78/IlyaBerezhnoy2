package org.example.shortlink.util;

import java.net.MalformedURLException;
import java.net.URL;

public class Validator {
    public static boolean isValidUrl(String url) {
        try {
            new URL(url);
            return true;
        } catch (MalformedURLException e) {
            return false;
        }
    }

    public static boolean isValidMaxClicks(int maxClicks) {
        return maxClicks >= 0;
    }
}