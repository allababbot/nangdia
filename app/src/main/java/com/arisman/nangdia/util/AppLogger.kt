package com.arisman.nangdia.util

import android.util.Log
import com.arisman.nangdia.BuildConfig

/**
 * Central logging facade.
 *
 * ViewModels and other classes log through this instead of calling
 * android.util.Log directly, so the implementation — tags, debug gating, or a
 * future swap to Timber — can change in exactly one place.
 *
 * Verbose levels (d/i/v/w) are stripped from release builds; errors are always
 * emitted so release-only issues remain diagnosable from logcat.
 */
object AppLogger {

    /** Default tag used when a caller doesn't supply its own. */
    const val DEFAULT_TAG = "Pilem"

    fun d(message: String, tag: String = DEFAULT_TAG) {
        if (BuildConfig.DEBUG) Log.d(tag, message)
    }

    fun i(message: String, tag: String = DEFAULT_TAG) {
        if (BuildConfig.DEBUG) Log.i(tag, message)
    }

    fun v(message: String, tag: String = DEFAULT_TAG) {
        if (BuildConfig.DEBUG) Log.v(tag, message)
    }

    fun w(message: String, tag: String = DEFAULT_TAG) {
        if (BuildConfig.DEBUG) Log.w(tag, message)
    }

    fun e(message: String, tag: String = DEFAULT_TAG) {
        Log.e(tag, message)
    }

    /** Error with an attached throwable (e.g. an uncaught crash). */
    fun e(message: String, throwable: Throwable, tag: String = DEFAULT_TAG) {
        Log.e(tag, message, throwable)
    }
}
