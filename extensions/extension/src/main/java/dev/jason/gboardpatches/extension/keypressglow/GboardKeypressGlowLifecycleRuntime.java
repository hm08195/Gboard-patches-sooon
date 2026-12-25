package dev.jason.gboardpatches.extension.keypressglow;

import android.view.View;

/** Thin lifecycle adapter; Gboard version bindings stay in the patch module. */
public final class GboardKeypressGlowLifecycleRuntime {
    private GboardKeypressGlowLifecycleRuntime() {
    }

    public static void onKeyBound(View view) {
        try {
            GboardKeypressGlowRuntime.onKeyBound(view);
        } catch (Throwable ignored) {
            // Stock key binding stays in effect.
        }
    }
}
