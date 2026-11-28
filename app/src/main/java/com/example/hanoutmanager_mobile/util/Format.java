package com.example.hanoutmanager_mobile.util;

import java.util.Locale;

/** Formatage des montants et des nombres saisis. */
public final class Format {

    private Format() { }

    public static String money(double value) {
        return String.format(Locale.FRANCE, "%.2f DH", value);
    }

    /** Accepte "12,5" ou "12.5". Retourne defaultValue si vide ou invalide. */
    public static double parseDouble(String text, double defaultValue) {
        if (text == null) return defaultValue;
        String t = text.trim().replace(',', '.');
        if (t.isEmpty()) return defaultValue;
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static int parseInt(String text, int defaultValue) {
        if (text == null) return defaultValue;
        String t = text.trim();
        if (t.isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Affiche un double sans ".0" inutile dans un champ de saisie. */
    public static String plain(double value) {
        if (value == Math.rint(value)) return String.valueOf((long) value);
        return String.valueOf(value);
    }

    public static String nonNull(String s) {
        return s == null ? "" : s;
    }
}
