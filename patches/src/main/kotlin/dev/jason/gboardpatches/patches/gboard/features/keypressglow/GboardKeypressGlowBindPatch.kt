package dev.jason.gboardpatches.patches.gboard.features.keypressglow

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * Hooks GboardVersionBindings.softKeyBind -- resolved for this project's target build as
 * SoftKeyView.s(SoftKeyDef, long): boolean, an INSTANCE method, so register p0 is the
 * SoftKeyView ("this") by Dalvik calling convention. s() fires whenever a key view is
 * (re)bound to its definition (layout/recycle), not only on finger-down, so the runtime
 * delegate (GboardKeypressGlowLifecycleRuntime.onKeyBound) attaches a plain
 * View.OnTouchListener the first time it sees each view and reacts to ACTION_DOWN from
 * there -- see the extension module for that half.
 */
internal val gboardKeypressGlowBindPatch = bytecodePatch(
    description = "在 SoftKeyView.s(...)（key-bind 方法）加入 Keypress Glow runtime delegate。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(GboardVersionBindings.softKeyBind)
            .applyKeypressGlowBindDelegate(RuntimeCallId.KEYPRESS_GLOW_RUNTIME_ON_BIND)
    }
}

internal fun MutableMethod.applyKeypressGlowBindDelegate(call: RuntimeCallId) {
    val abi = RuntimeAbiCatalog.abi(call)
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val existing = instructions.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        check(existing == 1 && instructions[0].isMethodReference(abi.reference)) {
            "Malformed keypress-glow bind delegate in $definingClass->$name"
        }
        return
    }
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0"))
}
