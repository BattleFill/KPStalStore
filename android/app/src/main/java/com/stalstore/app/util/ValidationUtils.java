package com.stalstore.app.util;

import android.text.TextUtils;
import android.util.Patterns;

public final class ValidationUtils {
    private ValidationUtils() {}

    public static final int PASSWORD_MIN_LENGTH = 8;

    public static boolean isEmail(String value) {
        return !TextUtils.isEmpty(value) && Patterns.EMAIL_ADDRESS.matcher(value).matches();
    }

    public static boolean isUsernameValid(String value) {
        return !TextUtils.isEmpty(value) && value.trim().length() >= 3;
    }

    public static boolean isLoginFieldValid(String value) {
        if (TextUtils.isEmpty(value)) return false;
        String trimmed = value.trim();
        return isEmail(trimmed) || isUsernameValid(trimmed);
    }

    public static boolean isPasswordStrong(String password) {
        if (TextUtils.isEmpty(password) || password.length() < PASSWORD_MIN_LENGTH) {
            return false;
        }
        boolean hasLower = false;
        boolean hasUpper = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLower && hasUpper && hasDigit;
    }

    public static boolean hasMinLength(String value, int minLength) {
        return !TextUtils.isEmpty(value) && value.trim().length() >= minLength;
    }

    public static boolean hasMaxLength(String value, int maxLength) {
        return value == null || value.trim().length() <= maxLength;
    }
}
