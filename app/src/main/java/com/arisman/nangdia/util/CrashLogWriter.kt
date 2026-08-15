package com.arisman.nangdia.util

import java.io.File
import java.io.IOException
import java.io.PrintWriter
import java.io.StringWriter
import java.time.Instant

/**
 * Persists crash reports to a rotating file inside [directory], so crashes
 * survive the process death that logcat cannot. Format is plain text with an
 * ISO timestamp and the full stack trace; the active file rolls into
 * numbered backups ([MAX_BACKUPS] of them) once it exceeds [maxSizeBytes].
 *
 * All I/O is defensive: a failure is swallowed rather than thrown, because
 * crash logging must never mask the original crash. Appends are synchronized
 * so concurrent crashes cannot interleave writes or corrupt rotation.
 */
class CrashLogWriter(
    private val directory: File,
    private val maxSizeBytes: Long = MAX_SIZE_BYTES,
    private val maxBackups: Int = MAX_BACKUPS,
    deviceInfoProvider: () -> DeviceInfo = { DeviceInfo.unknown() }
) {

    /** Device/app context baked into every entry; falls back to [DeviceInfo.unknown] if reading it fails. */
    private val deviceInfo: DeviceInfo = try {
        deviceInfoProvider()
    } catch (_: Throwable) {
        DeviceInfo.unknown()
    }

    companion object {
        const val LOG_FILE = "crash.log"
        const val MAX_SIZE_BYTES = 256L * 1024
        const val MAX_BACKUPS = 3

        /**
         * Lists the crash log files in [directory], newest first:
         * crash.log, crash.log.1, crash.log.2, … Unrelated files are ignored.
         */
        fun filesIn(directory: File): List<File> =
            directory.listFiles()
                ?.filter { file ->
                    file.isFile &&
                        (file.name == LOG_FILE || file.name.matches(Regex("crash\\.log\\.\\d+")))
                }
                ?.sortedBy { it.name }
                .orEmpty()
    }

    private val logFile = File(directory, LOG_FILE)

    @Synchronized
    fun append(message: String, throwable: Throwable) {
        try {
            directory.mkdirs()
            if (logFile.length() > maxSizeBytes) {
                rotate()
            }
            logFile.appendText(formatEntry(message, throwable) + "\n")
        } catch (_: IOException) {
            // Never let crash persistence throw or mask the original crash.
        }
    }

    /** Shifts backups down and rolls the active file into crash.log.1. */
    private fun rotate() {
        File(directory, "$LOG_FILE.$maxBackups").delete()
        for (i in maxBackups - 1 downTo 1) {
            val from = File(directory, "$LOG_FILE.$i")
            val to = File(directory, "$LOG_FILE.${i + 1}")
            if (from.exists()) {
                from.renameTo(to)
            }
        }
        if (logFile.exists()) {
            logFile.renameTo(File(directory, "$LOG_FILE.1"))
        }
    }

    private fun formatEntry(message: String, throwable: Throwable): String {
        val stack = StringWriter()
        throwable.printStackTrace(PrintWriter(stack))
        return buildString {
            appendLine("===== CRASH ${Instant.now()} =====")
            appendLine("Device: ${deviceInfo.manufacturer} ${deviceInfo.model}".trimEnd())
            appendLine("Android: ${deviceInfo.androidRelease} (SDK ${deviceInfo.sdkInt})")
            appendLine("App: ${deviceInfo.appVersionName} (${deviceInfo.appVersionCode})")
            appendLine(message)
            append(stack.toString())
            appendLine("=============================")
        }
    }
}
