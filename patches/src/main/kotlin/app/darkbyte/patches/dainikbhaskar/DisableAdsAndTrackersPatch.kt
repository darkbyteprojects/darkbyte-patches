package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DAINIKBHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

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

private val disableFirebaseMeasurementQueuePatch = patch {
    execute {
        OxeQueueTaskFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

private val disableThirdPartyAndAppTrackersPatch = patch {
    execute {
        FacebookSdkFullyInitializeFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        FacebookSdkAutoInitFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        ComscoreAnalyticsStartFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
        MixpanelFlushFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )
    }
}

@Suppress("unused")
val disableFirebaseTrackingPatch = patch(
    name = "Disable ads and trackers",
    description = "Disables Firebase Analytics and Crashlytics, Mixpanel, Comscore, Facebook SDK, Bhaskar tracking, app event telemetry, and banner/AdManager ad loading.",
    default = true
) {
    compatibleWith(DAINIKBHASKAR_COMPATIBILITY)

    dependsOn(disableFirebaseMeasurementQueuePatch)
    dependsOn(disableBhaskarServerTrackingPatch)
    dependsOn(disableThirdPartyAndAppTrackersPatch)
}