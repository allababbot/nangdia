package com.arisman.nangdia.util

import android.os.Build
import com.arisman.nangdia.BuildConfig

/** Device and app context captured for a crash log entry. */
data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val androidRelease: String,
    val sdkInt: Int,
    val appVersionName: String,
    val appVersionCode: Int
) {
    companion object {

        /** Reads the current device and app values from the build environment. */
        fun fromBuild(): DeviceInfo = DeviceInfo(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            androidRelease = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            appVersionName = BuildConfig.VERSION_NAME,
            appVersionCode = BuildConfig.VERSION_CODE
        )

        /** Placeholder used when device info cannot be read (e.g. unit tests). */
        fun unknown(): DeviceInfo = DeviceInfo("", "", "", 0, "", 0)
    }
}
