package com.stalstore.app;

import android.app.Application;

import com.stalstore.app.settings.ThemeManager;

public class StalstoreApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
    }
}
