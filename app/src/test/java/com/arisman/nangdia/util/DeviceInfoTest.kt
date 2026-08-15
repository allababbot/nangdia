package com.arisman.nangdia.util

import com.arisman.nangdia.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DeviceInfoTest {

    @Test
    fun `fromBuild reads the app version and sdk from the build environment`() {
        val info = DeviceInfo.fromBuild()

        assertEquals(BuildConfig.VERSION_NAME, info.appVersionName)
        assertEquals(BuildConfig.VERSION_CODE, info.appVersionCode)
        assertEquals(34, info.sdkInt)
        assertTrue(info.manufacturer.isNotBlank())
        assertTrue(info.model.isNotBlank())
    }
}
