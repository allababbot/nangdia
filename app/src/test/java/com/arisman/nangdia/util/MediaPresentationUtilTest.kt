package com.arisman.nangdia.util

import com.arisman.nangdia.domain.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaPresentationUtilTest {

    @Test
    fun `toDisplayMediaType maps show to tv series`() {
        assertEquals("TV Series", MediaPresentationUtil.toDisplayMediaType(MediaKind.SHOW))
    }

    @Test
    fun `toDisplayMediaType maps movie to movie`() {
        assertEquals("Movie", MediaPresentationUtil.toDisplayMediaType(MediaKind.MOVIE))
    }

    @Test
    fun `formatLongIndonesianDate formats iso date with indonesian month`() {
        assertEquals("15 Maret 2026", MediaPresentationUtil.formatLongIndonesianDate("2026-03-15"))
    }

    @Test
    fun `formatLongIndonesianDate falls back to raw value when parsing fails`() {
        assertEquals("unknown", MediaPresentationUtil.formatLongIndonesianDate("unknown"))
    }
}
