package com.arisman.nangdia.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashHandlerTest {

    @Test
    fun `logs the crash with thread context and delegates to the previous handler`() {
        val logged = mutableListOf<Pair<String, Throwable>>()
        var delegated: Pair<Thread, Throwable>? = null
        val previous = Thread.UncaughtExceptionHandler { thread, throwable ->
            delegated = thread to throwable
        }

        val handler = CrashHandler.handler(previous) { message, throwable ->
            logged += message to throwable
        }

        val boom = IllegalStateException("kaboom")
        val thread = Thread.currentThread()
        handler.uncaughtException(thread, boom)

        assertEquals(1, logged.size)
        assertTrue(logged[0].first.contains("Uncaught exception"))
        assertTrue(logged[0].first.contains("\"${thread.name}\""))
        assertSame(boom, logged[0].second)
        assertSame(thread, delegated?.first)
        assertSame(boom, delegated?.second)
    }

    @Test
    fun `still delegates to the previous handler when logging throws`() {
        var delegated = false
        val previous = Thread.UncaughtExceptionHandler { _, _ -> delegated = true }

        val handler = CrashHandler.handler(previous) { _, _ ->
            throw RuntimeException("log sink failed")
        }

        handler.uncaughtException(Thread.currentThread(), IllegalStateException("boom"))

        assertTrue(delegated)
    }

    @Test
    fun `handles a null previous handler without crashing`() {
        val handler = CrashHandler.handler(null) { _, _ -> }

        // Must not throw: nothing to delegate to after logging.
        handler.uncaughtException(Thread.currentThread(), IllegalStateException("boom"))
    }
}
