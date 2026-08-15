package com.arisman.nangdia.util

import android.content.Context
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Process-wide handler that logs uncaught exceptions — to logcat via
 * [AppLogger] and to a rotating on-disk file via [CrashLogWriter] — before
 * delegating to the platform's default handler, the one that shows the
 * "app stopped" dialog and kills the process.
 *
 * Install once from [android.app.Application.onCreate] via [install].
 */
object CrashHandler {

    private const val TAG = "CrashHandler"

    /** Crash reports live under the app's private files dir. */
    private const val CRASH_DIR = "crashes"

    private val installed = AtomicBoolean(false)

    /**
     * Replaces the default uncaught-exception handler with [handler], chained
     * to whatever was installed before, so platform behaviour (crash dialog,
     * process kill) is preserved. Idempotent — safe to call multiple times.
     */
    fun install(context: Context) {
        if (!installed.compareAndSet(false, true)) return
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        val writer = CrashLogWriter(File(context.filesDir, CRASH_DIR)) { DeviceInfo.fromBuild() }
        Thread.setDefaultUncaughtExceptionHandler(
            handler(previous) { message, throwable ->
                AppLogger.e(message, throwable, TAG)
                writer.append(message, throwable)
            }
        )
    }

    /**
     * Builds the handler: logs the crash (with thread context and the full
     * stack trace) and always forwards to [previous]. If logging itself
     * throws — e.g. the process is out of memory — the failure is swallowed so
     * the original crash is never masked and the handler cannot recurse.
     *
     * Exposed as a factory so unit tests can exercise it with a fake previous
     * handler and log sink without touching the process-wide default handler.
     */
    internal fun handler(
        previous: Thread.UncaughtExceptionHandler?,
        log: (message: String, throwable: Throwable) -> Unit
    ): Thread.UncaughtExceptionHandler = Thread.UncaughtExceptionHandler { thread, throwable ->
        try {
            log("Uncaught exception on thread \"${thread.name}\"", throwable)
        } catch (loggingFailure: Throwable) {
            // Fall through to the previous handler regardless.
        }
        previous?.uncaughtException(thread, throwable)
    }
}
