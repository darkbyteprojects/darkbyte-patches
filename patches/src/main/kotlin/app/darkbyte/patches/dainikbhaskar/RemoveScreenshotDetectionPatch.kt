package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DAINIKBHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val disableScreenCaptureCallbackPatch = patch {
    execute {
        try {
            RegisterScreenCaptureCallbackFingerprint.method.addInstructions(
                0,
                """
                    return-void
                """
            )
        } catch (ignored: Throwable) {
        }
    }
}

private fun clearLiteralSecure(fingerprint: Fingerprint) {
    try {
        val method = fingerprint.method
        val impl = method.implementation ?: return
        val instructions = impl.instructions
        for ((index, insn) in instructions.withIndex()) {
            if (insn is NarrowLiteralInstruction && (insn.narrowLiteral == 8192 || insn.narrowLiteral == 32768) && insn is OneRegisterInstruction) {
                val reg = insn.registerA
                method.replaceInstruction(index, "const/4 v$reg, 0x0")
            }
        }
    } catch (ignored: Throwable) {
    }
}

private val removeWebViewFlagSecurePatch = patch {
    execute {
        clearLiteralSecure(WebViewSecureFlagFingerprint)
    }
}

private val removeEpaperDestinationFlagSecurePatch = patch {
    execute {
        clearLiteralSecure(EpaperDestinationSecureFlagFingerprint)
    }
}

@Suppress("unused")
val removeScreenshotDetectionPatch = patch(
    name = "Remove Screenshot Detection",
    description = "Removes FLAG_SECURE (blank screen in screen mirroring) and disables screenshot detection callbacks.",
    default = true
) {
    compatibleWith(DAINIKBHASKAR_COMPATIBILITY)

    dependsOn(disableScreenCaptureCallbackPatch)
    dependsOn(removeWebViewFlagSecurePatch)
    dependsOn(removeEpaperDestinationFlagSecurePatch)
}
