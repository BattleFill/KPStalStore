package com.stalstore.app.settings;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Centralized helper for persisting and applying the theme selection across the app.
 */
public final class ThemeManager {
    private static final String PREFS_NAME = "stalstore";
    private static final String KEY_THEME = "app_theme";

    public enum ThemeOption { SYSTEM, LIGHT, DARK }

    private ThemeManager() {}

    public static void applySavedTheme(@NonNull Context context) {
        ThemeOption option = getSavedTheme(context);
        AppCompatDelegate.setDefaultNightMode(toNightMode(option));
    }

    public static void updateTheme(@NonNull Context context, @NonNull ThemeOption option) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_THEME, option.name()).apply();
        AppCompatDelegate.setDefaultNightMode(toNightMode(option));
    }

    @NonNull
    public static ThemeOption getSavedTheme(@NonNull Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String stored = prefs.getString(KEY_THEME, ThemeOption.SYSTEM.name());
        try {
            return ThemeOption.valueOf(stored);
        } catch (IllegalArgumentException ex) {
            return ThemeOption.SYSTEM;
        }
    }

    private static int toNightMode(ThemeOption option) {
        switch (option) {
            case LIGHT:
                return AppCompatDelegate.MODE_NIGHT_NO;
            case DARK:
                return AppCompatDelegate.MODE_NIGHT_YES;
            case SYSTEM:
            default:
                return AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }
}
