package app.darkbyte.patches.dainikbhaskar

import app.darkbyte.patches.shared.Constants.DAINIKBHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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
        val nonDbMethod = NonDbTrackingFetchFingerprint.method
        val resultSuccessType = nonDbMethod.implementation!!.instructions
            .lastOrNull { it.opcode == Opcode.NEW_INSTANCE }
            ?.let { ((it as ReferenceInstruction).reference as TypeReference).type }
            ?: error("Could not resolve Result.Success class in NonDBSampleApisTrackingWorker.executeWork")
        nonDbMethod.addInstructions(
            0,
            """
                new-instance v0, $resultSuccessType
                invoke-direct {v0}, $resultSuccessType-><init>()V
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
    }
}

@Suppress("unused")
val disableFirebaseTrackingPatch = patch(
    name = "Disable ads and trackers",
    description = "Disables Firebase Analytics, Mixpanel, Comscore, Facebook SDK, Bhaskar analytics tracking, and non-DB API telemetry.",
    default = true
) {
    compatibleWith(DAINIKBHASKAR_COMPATIBILITY)

    dependsOn(disableFirebaseMeasurementQueuePatch)
    dependsOn(disableBhaskarServerTrackingPatch)
    dependsOn(disableThirdPartyAndAppTrackersPatch)
}