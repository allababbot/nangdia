package com.arisman.nangdia.util

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CrashLogWriterTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun crash(message: String) = IllegalStateException(message)

    @Test
    fun `append writes a formatted crash report to the log file`() {
        val writer = CrashLogWriter(tempFolder.root)

        writer.append("Uncaught exception on thread \"main\"", crash("entry-1"))

        val content = File(tempFolder.root, CrashLogWriter.LOG_FILE).readText()
        assertTrue(content.contains("===== CRASH"))
        assertTrue(content.contains("Device:"))
        assertTrue(content.contains("Android:"))
        assertTrue(content.contains("App:"))
        assertTrue(content.contains("Uncaught exception on thread \"main\""))
        assertTrue(content.contains("java.lang.IllegalStateException: entry-1"))
        assertTrue(content.contains("CrashLogWriterTest"))
    }

    @Test
    fun `entry includes the device and app context header`() {
        val deviceInfo = DeviceInfo(
            manufacturer = "Google",
            model = "Pixel 7",
            androidRelease = "14",
            sdkInt = 34,
            appVersionName = "1.2.3",
            appVersionCode = 45
        )
        val writer = CrashLogWriter(tempFolder.root, deviceInfoProvider = { deviceInfo })

        writer.append("Uncaught exception on thread \"main\"", crash("entry-1"))

        val content = File(tempFolder.root, CrashLogWriter.LOG_FILE).readText()
        assertTrue(content.contains("Device: Google Pixel 7"))
        assertTrue(content.contains("Android: 14 (SDK 34)"))
        assertTrue(content.contains("App: 1.2.3 (45)"))
    }

    @Test
    fun `rotates the active file into numbered backups once the size limit is hit`() {
        val writer = CrashLogWriter(tempFolder.root, maxSizeBytes = 100, maxBackups = 2)

        writer.append("first crash", crash("entry-1"))
        assertTrue(File(tempFolder.root, CrashLogWriter.LOG_FILE).readText().contains("entry-1"))

        writer.append("second crash", crash("entry-2"))
        assertTrue(File(tempFolder.root, "crash.log.1").readText().contains("entry-1"))
        assertTrue(File(tempFolder.root, CrashLogWriter.LOG_FILE).readText().contains("entry-2"))

        writer.append("third crash", crash("entry-3"))
        assertTrue(File(tempFolder.root, "crash.log.2").readText().contains("entry-1"))
        assertTrue(File(tempFolder.root, "crash.log.1").readText().contains("entry-2"))
        assertTrue(File(tempFolder.root, CrashLogWriter.LOG_FILE).readText().contains("entry-3"))
        assertFalse(File(tempFolder.root, "crash.log.3").exists())
    }

    @Test
    fun `filesIn lists crash logs newest first and ignores unrelated files`() {
        File(tempFolder.root, "crash.log").writeText("a")
        File(tempFolder.root, "crash.log.1").writeText("b")
        File(tempFolder.root, "crash.log.2").writeText("c")
        File(tempFolder.root, "crash.log.").writeText("no digits")
        File(tempFolder.root, "other.txt").writeText("unrelated")

        val files = CrashLogWriter.filesIn(tempFolder.root)

        assertEquals(listOf("crash.log", "crash.log.1", "crash.log.2"), files.map { it.name })
    }

    @Test
    fun `filesIn returns an empty list when the directory does not exist`() {
        assertTrue(CrashLogWriter.filesIn(File(tempFolder.root, "missing")).isEmpty())
    }

    @Test
    fun `appending never throws even when the directory cannot be created`() {
        // A regular file in place of the directory: mkdirs() fails and the
        // write throws — CrashLogWriter must swallow it.
        val blockingFile = tempFolder.newFile("not-a-dir")
        val writer = CrashLogWriter(blockingFile)

        // Must not throw.
        writer.append("crash", crash("entry-1"))
    }
}
