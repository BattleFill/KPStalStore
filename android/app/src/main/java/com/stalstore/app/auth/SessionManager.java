package com.stalstore.app.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public class SessionManager {
    public static final String PREFS_NAME = "stalstore_auth";
    private static final String LEGACY_PREFS_NAME = "stalstore";
    private final SharedPreferences prefs;
    public static final String KEY_TOKEN = "access_token";
    private static final String KEY_REMEMBER = "remember_me";

    public SessionManager(Context context) {
        Context appContext = context.getApplicationContext();
        SharedPreferences authPrefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        migrateLegacyIfNeeded(appContext, authPrefs);
        this.prefs = authPrefs;
    }
    public void saveAccessToken(String token) { prefs.edit().putString(KEY_TOKEN, token).apply(); }
    public String getAccessToken() { return prefs.getString(KEY_TOKEN, null); }
    public void setRememberMe(boolean remember) { prefs.edit().putBoolean(KEY_REMEMBER, remember).apply(); }
    public boolean shouldRemember() { return prefs.getBoolean(KEY_REMEMBER, true); }
    public void clear() { prefs.edit().clear().apply(); }
    public void clearToken() { prefs.edit().remove(KEY_TOKEN).apply(); }
    
    public long getUserId() {
        String token = getAccessToken();
        if (token == null) return -1;
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) return -1;
            byte[] decoded = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            JSONObject payload = new JSONObject(new String(decoded, StandardCharsets.UTF_8));
            if (payload.has("sub")) {
                return payload.getLong("sub");
            }
            return payload.optLong("userId", -1);
        } catch (Exception e) {
            return -1;
        }
    }

    private void migrateLegacyIfNeeded(Context context, SharedPreferences target) {
        if (target.contains(KEY_TOKEN) || target.contains(KEY_REMEMBER)) {
            return;
        }
        SharedPreferences legacy = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE);
        boolean hasLegacyToken = legacy.contains(KEY_TOKEN);
        boolean hasLegacyRemember = legacy.contains(KEY_REMEMBER);
        if (!hasLegacyToken && !hasLegacyRemember) {
            return;
        }
        SharedPreferences.Editor editor = target.edit();
        if (hasLegacyToken) {
            editor.putString(KEY_TOKEN, legacy.getString(KEY_TOKEN, null));
        }
        if (hasLegacyRemember) {
            editor.putBoolean(KEY_REMEMBER, legacy.getBoolean(KEY_REMEMBER, true));
        }
        editor.apply();
    }
}

