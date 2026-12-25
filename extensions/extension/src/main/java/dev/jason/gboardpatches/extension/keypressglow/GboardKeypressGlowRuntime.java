package dev.jason.gboardpatches.extension.keypressglow;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Glow-on-keypress visual effect. Settings are read/written through the shared
 * GboardPatchesSettings store (same preferences file every other feature uses), so this
 * stays consistent with the rest of the project even before it gets a real row in the
 * Patches settings screen. The animation itself is plain Android View/Animator code with
 * no dependency on Gboard internals beyond the View it is handed.
 */
final class GboardKeypressGlowRuntime {
    private static final Map<View, View> OVERLAYS = new WeakHashMap<>();

    private GboardKeypressGlowRuntime() {
    }

    /** Called once per bind from GboardKeypressGlowLifecycleRuntime.onKeyBound. */
    static void onKeyBound(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                pulse(v);
            }
            return false; // never consume -- stock key handling is untouched
        });
    }

    private static void pulse(View view) {
        Context context = view.getContext();
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
        int intensity = GboardKeypressGlowSettings.readIntensity(preferences);
        if (intensity <= 0) {
            return;
        }

        View overlay = overlayFor(view);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(activeColor(context, preferences));
        overlay.setBackground(drawable);

        float peakAlpha = Math.max(0f, Math.min(1f, intensity / 100f));
        overlay.animate().cancel();
        overlay.setAlpha(peakAlpha);
        overlay.setScaleX(0.6f);
        overlay.setScaleY(0.6f);
        overlay.animate()
                .alpha(0f)
                .scaleX(1.15f)
                .scaleY(1.15f)
                .setDuration(220L)
                .withEndAction(() -> {
                    overlay.setScaleX(1f);
                    overlay.setScaleY(1f);
                })
                .start();
    }

    private static View overlayFor(View view) {
        synchronized (OVERLAYS) {
            View existing = OVERLAYS.get(view);
            if (existing != null) {
                return existing;
            }
        }

        View overlay = new View(view.getContext());
        overlay.setAlpha(0f);
        overlay.setClickable(false);
        overlay.setFocusable(false);

        ViewGroup parent = view.getParent() instanceof ViewGroup ? (ViewGroup) view.getParent() : null;
        if (parent != null) {
            int index = parent.indexOfChild(view);
            ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(view.getWidth(), view.getHeight());
            parent.addView(overlay, Math.min(index + 1, parent.getChildCount()), lp);
            // The key may already be laid out when its bind callback runs.
            // Position the overlay immediately, then keep it aligned on later layouts.
            overlay.layout(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
            view.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or_, ob) ->
                    overlay.layout(l, t, r, b));
        }
        synchronized (OVERLAYS) {
            OVERLAYS.put(view, overlay);
        }
        return overlay;
    }

    private static int activeColor(Context context, SharedPreferences preferences) {
        if (GboardKeypressGlowSettings.readUseAccentColor(preferences)) {
            Integer accent = resolveAccentColor(context);
            if (accent != null) {
                return accent;
            }
        }
        return GboardKeypressGlowSettings.readCustomColor(preferences);
    }

    private static Integer resolveAccentColor(Context context) {
        try {
            TypedValue typedValue = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.colorAccent, typedValue, true)) {
                return typedValue.data;
            }
        } catch (Throwable ignored) {
            // Fall through to the custom/default color.
        }
        return null;
    }


}
