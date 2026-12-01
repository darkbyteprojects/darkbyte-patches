package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DB_COMPATIBILITY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private object CrashlyticsFe2AsyncInitFingerprint : Fingerprint(
    definingClass = "Lfe2;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lyoe;")
)

private object CrashlyticsFe2SyncInitFingerprint : Fingerprint(
    definingClass = "Lfe2;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lyoe;")
)

private object BhaskarAnalyticsTrackFingerprint : Fingerprint(
    definingClass = "Lzr0;",
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;")
)

private object BhaskarAnalyticsIdentifyFingerprint : Fingerprint(
    definingClass = "Lzr0;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;")
)

private object NonDbTrackingFetchFingerprint : Fingerprint(
    definingClass = "Ltj8;",
    name = "fetchFromNetwork",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lha2;")
)

private object FirebaseLogEventTaskFingerprint : Fingerprint(
    definingClass = "Laxe;",
    name = "a",
    returnType = "V",
    parameters = emptyList()
)

private object FirebaseUserIdTaskFingerprint : Fingerprint(
    definingClass = "Lbwe;",
    name = "a",
    returnType = "V",
    parameters = emptyList()
)

private val disableFirebaseAnalyticsPatch = patch {
    execute {
        FirebaseLogEventTaskFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        FirebaseUserIdTaskFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val disableFirebaseCrashlyticsPatch = patch {
    execute {
        CrashlyticsFe2AsyncInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        CrashlyticsFe2SyncInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val disableBhaskarServerTrackingPatch = patch {
    execute {
        BhaskarAnalyticsTrackFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        BhaskarAnalyticsIdentifyFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        NonDbTrackingFetchFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                return-object v0
            """
        )
    }
}

@Suppress("unused")
val disableFirebaseTrackingPatch = patch(
    name = "Disable firebase tracking",
    description = "Disables Firebase Analytics, Crashlytics, and Bhaskar server-side tracking.",
    default = true
) {
    compatibleWith(DB_COMPATIBILITY)

    dependsOn(disableFirebaseAnalyticsPatch)
    dependsOn(disableFirebaseCrashlyticsPatch)
    dependsOn(disableBhaskarServerTrackingPatch)
}