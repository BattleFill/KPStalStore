package com.stalstore.app.settings;

import android.os.Bundle;
import android.widget.RadioGroup;

import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.stalstore.app.R;
import com.stalstore.app.settings.ThemeManager.ThemeOption;

public class SettingsActivity extends AppCompatActivity {
    private ThemeOption currentOption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.settings_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        currentOption = ThemeManager.getSavedTheme(this);
        RadioGroup themeGroup = findViewById(R.id.settings_theme_group);
        themeGroup.check(mapOptionToId(currentOption));

        themeGroup.setOnCheckedChangeListener((group, checkedId) -> applyThemeSelection(checkedId));

        MaterialButton closeButton = findViewById(R.id.settings_close_button);
        closeButton.setOnClickListener(v -> finish());
    }

    private void applyThemeSelection(@IdRes int checkedId) {
        ThemeOption selected = mapIdToOption(checkedId);
        if (selected == null || selected == currentOption) {
            return;
        }
        currentOption = selected;
        ThemeManager.updateTheme(this, selected);
        Snackbar.make(findViewById(android.R.id.content), R.string.theme_updated_message, Snackbar.LENGTH_SHORT).show();
    }

    @IdRes
    private int mapOptionToId(ThemeOption option) {
        switch (option) {
            case SYSTEM:
                return R.id.theme_option_system;
            case LIGHT:
                return R.id.theme_option_light;
            case DARK:
            default:
                return R.id.theme_option_dark;
        }
    }

    private ThemeOption mapIdToOption(@IdRes int id) {
        if (id == R.id.theme_option_light) return ThemeOption.LIGHT;
        if (id == R.id.theme_option_dark) return ThemeOption.DARK;
        if (id == R.id.theme_option_system) return ThemeOption.SYSTEM;
        return null;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
