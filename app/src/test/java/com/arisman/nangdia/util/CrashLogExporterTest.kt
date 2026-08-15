package com.arisman.nangdia.util

import android.content.Intent
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CrashLogExporterTest {

    private val context = RuntimeEnvironment.getApplication()

    private val crashesDir: File
        get() = File(context.filesDir, "crashes")

    private fun writeCrashLog(name: String) {
        crashesDir.mkdirs()
        File(crashesDir, name).writeText("===== CRASH =====\n")
    }

    @Test
    fun `crashLogFiles lists crash logs newest first and ignores unrelated files`() {
        writeCrashLog("crash.log")
        writeCrashLog("crash.log.1")
        writeCrashLog("other.txt")

        val files = CrashLogExporter(context).crashLogFiles()

        assertEquals(listOf("crash.log", "crash.log.1"), files.map { it.name })
    }

    @Test
    fun `hasCrashLogs is false when no crash files exist`() {
        assertFalse(CrashLogExporter(context).hasCrashLogs())
    }

    @Test
    fun `buildShareIntent returns null when there are no crash logs`() {
        assertNull(CrashLogExporter(context).buildShareIntent())
    }

    @Test
    fun `buildShareIntent attaches the crash files with read permission`() {
        writeCrashLog("crash.log")

        val intent = CrashLogExporter(context).buildShareIntent()

        assertTrue(intent != null)
        assertEquals(Intent.ACTION_SEND_MULTIPLE, intent!!.action)
        assertEquals("text/plain", intent.type)
        val stream = intent.getParcelableArrayListExtra<android.net.Uri>(Intent.EXTRA_STREAM)
        assertEquals(1, stream?.size)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(intent.hasExtra(Intent.EXTRA_SUBJECT))
        assertTrue(intent.hasExtra(Intent.EXTRA_TEXT))
    }
}
