package com.example.hanoutmanager_mobile.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.hanoutmanager_mobile.model.User;
import com.google.gson.Gson;

/**
 * Stocke dans les SharedPreferences :
 *  - l'adresse du serveur backend
 *  - l'utilisateur connecté (le backend ne gère pas de token)
 */
public class SessionManager {

    public static final String DEFAULT_BASE_URL = "http://10.0.2.2:8081/";

    private static final String PREFS = "hanout_session";
    private static final String KEY_BASE_URL = "base_url";
    private static final String KEY_USER = "user_json";

    private static final Gson GSON = new Gson();
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ── Adresse du serveur ──
    public String getBaseUrl() {
        return normalizeUrl(prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL));
    }

    public void setBaseUrl(String url) {
        prefs.edit().putString(KEY_BASE_URL, normalizeUrl(url)).apply();
    }

    /** "192.168.1.10:8081" -> "http://192.168.1.10:8081/" */
    public static String normalizeUrl(String url) {
        String u = url == null ? "" : url.trim();
        if (u.isEmpty()) return DEFAULT_BASE_URL;
        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "http://" + u;
        if (!u.endsWith("/")) u = u + "/";
        return u;
    }

    // ── Utilisateur connecté ──
    public void saveUser(User user) {
        prefs.edit().putString(KEY_USER, GSON.toJson(user)).apply();
    }

    public User getUser() {
        String json = prefs.getString(KEY_USER, null);
        if (json == null) return null;
        try {
            return GSON.fromJson(json, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isLoggedIn() {
        return getUser() != null;
    }

    public void logout() {
        prefs.edit().remove(KEY_USER).apply();
    }
}
