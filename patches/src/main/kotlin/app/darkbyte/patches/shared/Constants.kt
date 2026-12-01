package app.darkbyte.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val DB_COMPATIBILITY = Compatibility(
        name = "Divya Bhaskar",
        packageName = "com.ak.ta.divya.bhaskar.activity",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE31E24, // DB red
        targets = listOf(
            AppTarget(
                version = "17.2.0",
                isExperimental = false
            )
        )
    )
}