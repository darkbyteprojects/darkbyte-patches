package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DB_COMPATIBILITY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

// Forces ur3.e = false so fetchFromNetwork() sends enbS="idovh" (legacy unlocked mode) instead of null
private object EpaperEditionFetchNetworkFingerprint : Fingerprint(
    definingClass = "Lur3;",
    name = "fetchFromNetwork",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lha2;")
)

private object EpaperResponseHandlerFingerprint : Fingerprint(
    definingClass = "Les3;",
    name = "g",
    returnType = "V",
    parameters = listOf("Lrs2;", "Z")
)

private object EpaperSubsIntroFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionIntroFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

private object EpaperSubsExpireFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionExpireFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

private object EpaperDetailSubsIntroFragmentFingerprint : Fingerprint(
    definingClass = "Lcom/dainikbhaskar/epaper/subscription/ui/EpaperDetailSubscriptionIntroFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

private val forceLegacyEditionParamPatch = patch {
    execute {
        EpaperEditionFetchNetworkFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                iput-boolean v0, p0, Lur3;->e:Z
            """
        )
    }
}

private val bypassEpaper2004StatusCodePatch = patch {
    execute {
        EpaperResponseHandlerFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                iput v0, p1, Lrs2;->a:I
            """
        )
    }
}

private val dismissEpaperIntroPaywallPatch = patch {
    execute {
        EpaperSubsIntroFragmentFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscription_expire_open_epaper"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionIntroFragment;->i(Ljava/lang/String;)V
            """
        )
    }
}

private val dismissEpaperExpirePaywallPatch = patch {
    execute {
        EpaperSubsExpireFragmentFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscription_expire_open_epaper"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperSubscriptionExpireFragment;->i(Ljava/lang/String;)V
            """
        )
    }
}

private val dismissEpaperDetailPaywallPatch = patch {
    execute {
        EpaperDetailSubsIntroFragmentFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscription_expire_open_epaper"
                invoke-virtual {p0, v0}, Lcom/dainikbhaskar/epaper/subscription/ui/EpaperDetailSubscriptionIntroFragment;->i(Ljava/lang/String;)V
            """
        )
    }
}

@Suppress("unused")
val unlockEpaperPatch = patch(
    name = "Unlock E-Paper",
    description = "Uses legacy unlocked edition parameter and bypasses e-paper subscription gates.",
    default = true
) {
    compatibleWith(DB_COMPATIBILITY)
    dependsOn(forceLegacyEditionParamPatch)
    dependsOn(bypassEpaper2004StatusCodePatch)
    dependsOn(dismissEpaperIntroPaywallPatch)
    dependsOn(dismissEpaperExpirePaywallPatch)
    dependsOn(dismissEpaperDetailPaywallPatch)
}