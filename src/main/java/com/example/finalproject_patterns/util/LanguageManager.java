package com.example.finalproject_patterns.util;

import com.example.finalproject_patterns.exception.DataAccessException;
import com.example.finalproject_patterns.exception.ServiceException;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class LanguageManager {

    private static final String BASE_NAME = "messages";

    private static Locale locale = Locale.ENGLISH;
    private static ResourceBundle bundle = load(locale);

    private LanguageManager() {
    }

    private static ResourceBundle load(Locale l) {
        return ResourceBundle.getBundle(BASE_NAME, l);
    }

    public static void setLanguage(String code) {
        setLocale("FR".equalsIgnoreCase(code)
                ? Locale.FRENCH
                : Locale.ENGLISH);
    }

    public static void setLocale(Locale newLocale) {
        locale = newLocale;
        bundle = load(newLocale);
    }

    public static Locale getLocale() {
        return locale;
    }

    public static String getLanguageCode() {
        return Locale.FRENCH.getLanguage()
                .equals(locale.getLanguage()) ? "FR" : "EN";
    }

    public static String get(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException | NullPointerException e) {
            return "!" + key + "!";
        }
    }

    public static String format(String key, Object... args) {
        return new MessageFormat(get(key), locale).format(args);
    }

    public static String statusText(
            String status,
            Integer waitlistPosition) {

        if (status == null) {
            return "";
        }

        if ("CONFIRMED".equalsIgnoreCase(status)) {
            return get("status.confirmed");
        }

        if ("WAITLISTED".equalsIgnoreCase(status)) {
            String position = waitlistPosition == null
                    ? "?"
                    : String.valueOf(waitlistPosition);

            return format("status.waitlisted", position);
        }

        return status;
    }

    public static String messageOf(Throwable error) {
        if (error instanceof ServiceException serviceError) {
            return get(serviceError.getMessageKey());
        }

        if (error instanceof DataAccessException) {
            return get("error.database");
        }

        return get("error.unexpected");
    }
}
