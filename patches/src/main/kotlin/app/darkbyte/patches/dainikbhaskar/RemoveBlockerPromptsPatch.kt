package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DB_COMPATIBILITY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private object BlockerScreenActivityFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/features/blockerscreen/ui/BlockerScreenActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

private val autoCloseBlockerActivityPatch = patch {
    execute {
        BlockerScreenActivityFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
            """
        )
    }
}

@Suppress("unused")
val removeBlockerPromptsPatch = patch(
    name = "Remove Blocker Prompts",
    description = "Automatically closes full-screen in-app promotional/blocker screens.",
    default = true
) {
    compatibleWith(DB_COMPATIBILITY)

    dependsOn(autoCloseBlockerActivityPatch)
}