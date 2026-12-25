package dev.jason.gboardpatches.patches.gboard.features.keypressglow

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val KEYPRESS_GLOW_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.keypress_glow"

internal val gboardKeypressGlowFeatureMarkerPatch = resourcePatch(
    description = "標記 Keypress Glow feature 已被打入 target APK。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(KEYPRESS_GLOW_FEATURE_MARKER) }
}
