package app.darkbyte.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val DIVYABHASKAR_COMPATIBILITY = Compatibility(
        name = "Divya Bhaskar",
        packageName = "com.ak.ta.divya.bhaskar.activity",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFE9723, // DB orange
        targets = listOf(
            AppTarget(
                version = "17.4.0",
                versionCode = 706,
                isExperimental = false
            )
        )
    )

    val DAINIKBHASKAR_COMPATIBILITY = Compatibility(
        name = "Dainik Bhaskar",
        packageName = "com.ak.ta.dainikbhaskar.activity",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFE9723, // DB orange
        targets = listOf(
            AppTarget(
                version = "17.4.0",
                versionCode = 706,
                isExperimental = false
            )
        )
    )

    val CREX_COMPATIBILITY = Compatibility(
        name = "CREX",
        packageName = "in.cricketexchange.app.cricketexchange",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xA8805C,
        targets = listOf(
            AppTarget(
                version = "26.12.05"
            )
        )
    )

    val HABITKIT_COMPATIBILITY = Compatibility(
        name = "HabitKit",
        packageName = "com.roehl.habitkit",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "1.19.5"
            )
        )
    )
}