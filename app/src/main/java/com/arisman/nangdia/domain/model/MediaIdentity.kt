package com.arisman.nangdia.domain.model

enum class MediaKind(val wire: String) {
    MOVIE("movie"),
    SHOW("show");

    companion object {
        fun fromWire(wire: String?): MediaKind = when (wire?.lowercase()) {
            "tv", "show" -> SHOW
            else -> MOVIE
        }
    }
}

enum class MediaProvider(val value: String) {
    IMDB("imdb"),
    TMDB("tmdb"),
    TRAKT("trakt");

    companion object {
        fun fromValue(value: String?): MediaProvider = when (value?.lowercase()) {
            "imdb" -> IMDB
            "trakt" -> TRAKT
            else -> TMDB
        }

        fun forResult(result: MediaSearchResult): MediaProvider = when {
            result.imdbId != null -> IMDB
            result.traktId != null -> TRAKT
            else -> TMDB
        }
    }
}

data class MediaIdentity(
    val id: String,
    val kind: MediaKind,
    val provider: MediaProvider
) {
    fun watchlistId(): String = "${provider.value}_$id"

    fun toRoute(): String = "detail/$id/${kind.wire}/${provider.value}"

    fun toSeasonsRoute(): String = "media_seasons/$id/${kind.wire}/${provider.value}"

    companion object {
        fun forResult(result: MediaSearchResult): MediaIdentity {
            val id = result.imdbId ?: result.tmdbId?.toString() ?: result.traktId?.toString() ?: result.id.toString()
            return MediaIdentity(id = id, kind = result.mediaType, provider = MediaProvider.forResult(result))
        }

        fun fromRouteArgs(id: String, kind: String, provider: String): MediaIdentity =
            MediaIdentity(id = id, kind = MediaKind.fromWire(kind), provider = MediaProvider.fromValue(provider))
    }
}
