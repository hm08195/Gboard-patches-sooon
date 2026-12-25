package dev.jason.gboardpatches.extension.keypressglow;

import android.content.SharedPreferences;

public final class GboardKeypressGlowSettings {
    public static final String PREF_KEY_INTENSITY = "pref_keypress_glow_intensity";
    public static final String PREF_KEY_USE_ACCENT_COLOR = "pref_keypress_glow_use_accent_color";
    public static final String PREF_KEY_CUSTOM_COLOR = "pref_keypress_glow_custom_color";

    public static final int DEFAULT_INTENSITY = 60;
    public static final boolean DEFAULT_USE_ACCENT_COLOR = true;
    public static final int DEFAULT_CUSTOM_COLOR = 0xFF4FC3F7;

    private GboardKeypressGlowSettings() {
    }

    public static int readIntensity(SharedPreferences preferences) {
        if (preferences == null) {
            return DEFAULT_INTENSITY;
        }
        int value = preferences.getInt(PREF_KEY_INTENSITY, DEFAULT_INTENSITY);
        return Math.max(0, Math.min(100, value));
    }

    public static boolean readUseAccentColor(SharedPreferences preferences) {
        return preferences == null
                ? DEFAULT_USE_ACCENT_COLOR
                : preferences.getBoolean(PREF_KEY_USE_ACCENT_COLOR, DEFAULT_USE_ACCENT_COLOR);
    }

    public static int readCustomColor(SharedPreferences preferences) {
        return preferences == null
                ? DEFAULT_CUSTOM_COLOR
                : preferences.getInt(PREF_KEY_CUSTOM_COLOR, DEFAULT_CUSTOM_COLOR);
    }
}
