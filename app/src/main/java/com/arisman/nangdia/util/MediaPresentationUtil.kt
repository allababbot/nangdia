package com.arisman.nangdia.util

import com.arisman.nangdia.domain.model.MediaKind
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object MediaPresentationUtil {

    private val indonesianLocale = Locale("id", "ID")
    private val longDateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", indonesianLocale)

    fun toDisplayMediaType(mediaType: MediaKind?): String {
        return when (mediaType) {
            MediaKind.SHOW -> "TV Series"
            MediaKind.MOVIE, null -> "Movie"
        }
    }

    fun formatLongIndonesianDate(rawDate: String): String {
        return try {
            LocalDate.parse(rawDate).format(longDateFormatter)
        } catch (_: Exception) {
            rawDate
        }
    }
}
