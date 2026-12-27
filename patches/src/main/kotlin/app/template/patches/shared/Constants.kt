package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {

    val BATTERYGURU_COMPATIBILITY = Compatibility(
        name = "Battery Guru",
        packageName = "com.paget96.batteryguru",
        appIconColor = 0x146478,
        targets = listOf(
            AppTarget(version = "2.5.0.8", versionCode = 732),
            AppTarget(version = "2.5.1.5", versionCode = 750),
        )
    )

    val PRIVACYKIT_COMPATIBILITY = Compatibility(
        name = "Privacy Kit",
        packageName = "com.sal.privacykit",
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(version = "3.7.1", versionCode = 112),
        )
    )

    val REMAKE_FACE_AI_COMPATIBILITY = Compatibility(
        name = "Remake Face AI",
        packageName = "com.dirgasena.remakefaceai",
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "1.1.1"),
        )
    )

    val YATSEWIDGETFREE_COMPATIBILITY = Compatibility(
        name = "Yatse",
        packageName = "org.leetzone.android.yatsewidgetfree",
        targets = listOf(
            AppTarget(version = "12.0.0", versionCode = 31108308, minSdk = 24),
        ),
        apkFileType = ApkFileType.APK,
    )

    val PROTONVPN_COMPATIBILITY = Compatibility(
        name = "Proton VPN",
        packageName = "ch.protonvpn.android",
        appIconColor = 0x6D4AFF,
        targets = listOf(
            AppTarget(version = "5.20.57.0", versionCode = 605205700),
            AppTarget(version = "5.20.98.0", versionCode = 605209800),
        )
    )

    val FACESWAP_COMPATIBILITY = Compatibility(
        name = "FaceSwap AI",
        packageName = "com.jsxface.faceswap",
        appIconColor = 0xFF5722,
        targets = listOf(
            AppTarget(version = "3.0.2", versionCode = 302, minSdk = 29),
        )
    )

    val SWAPFY_COMPATIBILITY = Compatibility(
        name = "Swapify",
        packageName = "com.swapface.androidapp",
        targets = listOf(
            AppTarget(version = "4.15.03", versionCode = 280),
        )
    )

    val FREEBUFF_COMPATIBILITY = Compatibility(
        name = "Freebuff",
        packageName = "com.freebuff.app",
        targets = listOf(
            AppTarget(version = "1.1.6", versionCode = 30, minSdk = 29),
        )
    )
}
