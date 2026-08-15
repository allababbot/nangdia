package com.arisman.nangdia.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.arisman.nangdia.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides access to the on-disk crash reports (written by [CrashLogWriter])
 * for sharing out of the app, e.g. from a Settings screen for bug reports.
 *
 * Files are exposed through a [FileProvider] so the receiving app gets a
 * content:// URI with read permission — no raw file paths cross the Intent.
 */
@Singleton
class CrashLogExporter @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val crashDirectory: File
        get() = File(context.filesDir, CRASH_DIR)

    /** Crash log files, newest first (crash.log, crash.log.1, …). */
    fun crashLogFiles(): List<File> = CrashLogWriter.filesIn(crashDirectory)

    fun hasCrashLogs(): Boolean = crashLogFiles().isNotEmpty()

    /**
     * Builds an ACTION_SEND_MULTIPLE intent carrying every crash log file, or
     * null when there are none. The caller is expected to wrap it in a
     * chooser.
     */
    fun buildShareIntent(): Intent? {
        val files = crashLogFiles()
        if (files.isEmpty()) return null
        val uris = files.map { file ->
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
        return Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "text/plain"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            putExtra(Intent.EXTRA_SUBJECT, "Nangdia crash log")
            putExtra(
                Intent.EXTRA_TEXT,
                "Crash report for Nangdia ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private companion object {
        const val CRASH_DIR = "crashes"
    }
}
