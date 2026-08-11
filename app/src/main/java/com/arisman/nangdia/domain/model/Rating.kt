package com.arisman.nangdia.domain.model

data class DisplayRating(
    val source: String,
    val shortName: String,
    val score: Int?,
    val label: String,
    val order: Int,
    val tone: RatingTone,
    val url: String?,
    val votes: Int?
)

enum class RatingTone {
    HIGH, MEDIUM, LOW, NEUTRAL;

    companion object {
        fun fromScore(score: Int?): RatingTone {
            if (score == null) return NEUTRAL
            return when {
                score >= 70 -> HIGH
                score >= 40 -> MEDIUM
                else -> LOW
            }
        }
    }
}

object Rating {

    fun fromRaw(
        source: String,
        value: Double?,
        score: Double?,
        votes: Int?,
        url: String?
    ): DisplayRating {
        val token = normalizeSource(source)
        val kind = classify(token)
        val normalized = normalizeScore(kind, value, score)
        return DisplayRating(
            source = source,
            shortName = shortName(source, token, kind),
            score = normalized,
            label = formatLabel(kind, value, score, normalized),
            order = orderOf(kind),
            tone = RatingTone.fromScore(normalized),
            url = url,
            votes = votes
        )
    }

    fun scoreFromMdbList(
        score: Int?,
        scoreAverage: Double?,
        rating: Double?,
        mdblistScore: Int?
    ): Int? = score ?: scoreAverage?.toInt() ?: mdblistScore ?: rating?.times(10)?.toInt()

    fun scoreFromTmdb(voteAverage: Double?): Int? = voteAverage?.times(10)?.toInt()

    fun sourceUrl(rating: DisplayRating, detail: MediaDetail): String? {
        if (!rating.url.isNullOrEmpty() && rating.url != "null" && rating.url.startsWith("http")) {
            return rating.url
        }
        val kind = classify(normalizeSource(rating.source))
        val titleQuery = detail.title.replace(" ", "%20")
        return when (kind) {
            SourceKind.IMDB ->
                if (!detail.imdbId.isNullOrEmpty()) "https://www.imdb.com/title/${detail.imdbId}/" else null
            SourceKind.TMDB ->
                detail.tmdbId?.let { "https://www.themoviedb.org/${detail.mediaType}/$it" }
            SourceKind.TRAKT ->
                if (!detail.imdbId.isNullOrEmpty()) "https://trakt.tv/search/imdb/${detail.imdbId}" else null
            SourceKind.LETTERBOXD ->
                if (!detail.imdbId.isNullOrEmpty()) "https://letterboxd.com/imdb/${detail.imdbId}" else null
            SourceKind.ROGER_EBERT ->
                "https://www.rogerebert.com/search?q=$titleQuery"
            SourceKind.ROTTEN_TOMATOES, SourceKind.POPCORN ->
                if (!detail.rtSlug.isNullOrEmpty()) {
                    val mediaBase = if (detail.mediaType == "show" || detail.mediaType == "tv") "tv" else "m"
                    "https://www.rottentomatoes.com/$mediaBase/${detail.rtSlug}"
                } else {
                    "https://www.rottentomatoes.com/search?search=$titleQuery"
                }
            SourceKind.METACRITIC ->
                "https://www.metacritic.com/search/all/$titleQuery/results"
            SourceKind.MYANIME_LIST ->
                "https://myanimelist.net/search/all?q=$titleQuery"
            SourceKind.MDBLIST ->
                if (!detail.imdbId.isNullOrEmpty()) {
                    val mediaBase = if (detail.mediaType == "show" || detail.mediaType == "tv") "show" else "movie"
                    "https://mdblist.com/$mediaBase/${detail.imdbId}"
                } else null
            SourceKind.METACRITIC_USER, SourceKind.UNKNOWN -> null
        }
    }

    private fun normalizeScore(kind: SourceKind, value: Double?, score: Double?): Int? {
        val scoreOrValue = score ?: value
        val normalized = when (kind) {
            SourceKind.METACRITIC_USER ->
                (value ?: score?.let { if (it <= 10.0) it else it / 10.0 })?.times(10)
            SourceKind.MDBLIST, SourceKind.UNKNOWN, SourceKind.ROGER_EBERT ->
                scoreOrValue?.let(::normalizeUnknownScale)
            SourceKind.LETTERBOXD ->
                scoreOrValue?.let(::normalizeLetterboxdScale)
            SourceKind.IMDB, SourceKind.TMDB, SourceKind.TRAKT, SourceKind.MYANIME_LIST,
            SourceKind.METACRITIC, SourceKind.ROTTEN_TOMATOES, SourceKind.POPCORN ->
                scoreOrValue?.let(::normalizeHundredScale)
        }
        return normalized?.toInt()?.coerceIn(0, 100)
    }

    private fun formatLabel(
        kind: SourceKind,
        value: Double?,
        score: Double?,
        normalizedScore: Int?
    ): String {
        val metacriticUserValue = value ?: score?.let { if (it <= 10.0) it else it / 10.0 }
        val displayValue = value ?: score?.let { s ->
            when (kind) {
                SourceKind.LETTERBOXD -> if (s <= 5.0) s else if (s <= 10.0) s else s / 20.0
                SourceKind.IMDB, SourceKind.TMDB, SourceKind.TRAKT, SourceKind.MYANIME_LIST ->
                    if (s <= 10.0) s else s / 10.0
                else -> s
            }
        }
        return when (kind) {
            SourceKind.METACRITIC_USER ->
                metacriticUserValue?.let { "${trimTrailingZero(it)}/10" } ?: "N/A"
            SourceKind.IMDB, SourceKind.TMDB, SourceKind.TRAKT, SourceKind.MYANIME_LIST ->
                "${displayValue?.let(::trimTrailingZero) ?: "N/A"}/10"
            SourceKind.LETTERBOXD ->
                "${displayValue?.let(::trimTrailingZero) ?: "N/A"}/5"
            SourceKind.METACRITIC ->
                "${displayValue?.toInt() ?: "N/A"}/100"
            SourceKind.ROTTEN_TOMATOES ->
                "${displayValue?.toInt() ?: "N/A"}%"
            SourceKind.POPCORN, SourceKind.MDBLIST, SourceKind.UNKNOWN, SourceKind.ROGER_EBERT ->
                normalizedScore?.let { "$it%" } ?: "N/A"
        }
    }

    private fun shortName(source: String, token: String, kind: SourceKind): String = when (kind) {
        SourceKind.METACRITIC_USER -> "MC User"
        SourceKind.METACRITIC -> "MC"
        SourceKind.POPCORN -> "Popcorn"
        SourceKind.ROGER_EBERT -> "Ebert"
        SourceKind.ROTTEN_TOMATOES -> "Tomato"
        SourceKind.IMDB -> "IMDb"
        SourceKind.TMDB -> "TMDB"
        SourceKind.LETTERBOXD -> "LBxD"
        SourceKind.TRAKT -> "Trakt"
        SourceKind.MYANIME_LIST -> "MAL"
        SourceKind.MDBLIST -> "MdbL"
        SourceKind.UNKNOWN -> source.take(6).uppercase()
    }

    private fun orderOf(kind: SourceKind): Int = when (kind) {
        SourceKind.IMDB -> 1
        SourceKind.ROTTEN_TOMATOES -> 2
        SourceKind.POPCORN -> 3
        SourceKind.METACRITIC_USER -> 4
        SourceKind.METACRITIC -> 5
        SourceKind.TMDB -> 6
        SourceKind.TRAKT -> 7
        SourceKind.LETTERBOXD -> 8
        SourceKind.ROGER_EBERT -> 9
        SourceKind.MYANIME_LIST -> 10
        SourceKind.MDBLIST, SourceKind.UNKNOWN -> 99
    }

    private fun normalizeSource(source: String): String = source.lowercase().replace(" ", "")

    private fun classify(token: String): SourceKind = when {
        token.contains("metacriticuser") -> SourceKind.METACRITIC_USER
        token.contains("metacritic") -> SourceKind.METACRITIC
        token == "popcorn" || token.contains("tomatoesaudience") || token.contains("rottentomatoesaudience") ->
            SourceKind.POPCORN
        token.contains("rogerebert") -> SourceKind.ROGER_EBERT
        token.contains("rotten") || token.contains("tomatoes") || token == "rt" -> SourceKind.ROTTEN_TOMATOES
        token.contains("letterboxd") -> SourceKind.LETTERBOXD
        token.contains("myanimelist") || token == "mal" -> SourceKind.MYANIME_LIST
        token.contains("imdb") -> SourceKind.IMDB
        token.contains("tmdb") || token.contains("themoviedb") -> SourceKind.TMDB
        token.contains("trakt") || token == "trakttv" -> SourceKind.TRAKT
        token.contains("mdblist") -> SourceKind.MDBLIST
        else -> SourceKind.UNKNOWN
    }

    private fun normalizeHundredScale(value: Double): Double? = when {
        value <= 10.0 -> value * 10
        else -> value
    }

    private fun normalizeLetterboxdScale(value: Double): Double? = when {
        value <= 5.0 -> value * 20
        value <= 10.0 -> value * 10
        else -> value
    }

    private fun normalizeUnknownScale(value: Double): Double? = when {
        value <= 5.0 -> value * 20
        value <= 10.0 -> value * 10
        else -> value
    }

    private fun trimTrailingZero(value: Double): String {
        val whole = value.toInt()
        return if (value == whole.toDouble()) whole.toString() else value.toString()
    }

    private enum class SourceKind {
        METACRITIC_USER,
        METACRITIC,
        POPCORN,
        ROGER_EBERT,
        ROTTEN_TOMATOES,
        LETTERBOXD,
        MYANIME_LIST,
        IMDB,
        TMDB,
        TRAKT,
        MDBLIST,
        UNKNOWN
    }
}
