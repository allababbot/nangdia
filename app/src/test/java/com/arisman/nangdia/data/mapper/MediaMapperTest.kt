package com.arisman.nangdia.data.mapper

import com.arisman.nangdia.data.remote.dto.CastMemberDto
import com.arisman.nangdia.data.remote.dto.TmdbCreditsResponse
import com.arisman.nangdia.data.remote.dto.TmdbDetailResponse
import com.arisman.nangdia.data.remote.dto.TmdbGenreDto
import com.arisman.nangdia.data.remote.dto.TmdbSearchResponse
import com.arisman.nangdia.data.remote.dto.TmdbSearchResultDto
import com.arisman.nangdia.data.remote.dto.TmdbSeasonDto
import com.arisman.nangdia.data.remote.dto.MdbListItem
import com.arisman.nangdia.data.remote.dto.Rating
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaKind
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaMapperTest {

    @Test
    fun `tmdb discover tv result uses fallback media type when media type field is missing`() {
        val dto = TmdbSearchResultDto(
            id = 10,
            name = "The Bear",
            mediaType = null,
            firstAirDate = "2023-01-01",
            voteAverage = 8.1
        )

        val result = dto.toMediaSearchResult(fallbackMediaType = MediaKind.SHOW)

        assertEquals(MediaKind.SHOW, result.mediaType)
    }

    @Test
    fun `tmdb discover movie result keeps movie fallback when media type field is missing`() {
        val dto = TmdbSearchResultDto(
            id = 11,
            title = "Dune",
            mediaType = null,
            releaseDate = "2024-01-01",
            voteAverage = 8.0
        )

        val result = dto.toMediaSearchResult(fallbackMediaType = MediaKind.MOVIE)

        assertEquals(MediaKind.MOVIE, result.mediaType)
    }

    @Test
    fun `mdblist item falls back to score average when explicit score is missing`() {
        val item = MdbListItem(
            id = 578,
            title = "Jaws",
            year = 1975,
            type = "movie",
            score = null,
            scoreAverage = 86.0,
            rating = null,
            ratings = emptyList()
        )

        val result = item.toMediaSearchResult()

        assertEquals(86, result.score)
    }

    @Test
    fun `mdblist item falls back to mdblist rating when score fields are missing`() {
        val item = MdbListItem(
            id = 100,
            title = "Sample",
            year = 2024,
            type = "movie",
            score = null,
            scoreAverage = null,
            rating = null,
            ratings = listOf(
                Rating(source = "imdb", value = 7.0, score = 70.0, votes = null, url = null),
                Rating(source = "mdblist", value = null, score = 68.0, votes = null, url = null)
            )
        )

        val result = item.toMediaSearchResult()

        assertEquals(68, result.score)
    }

    @Test
    fun `bootstrap builds media detail from tmdb movie response`() {
        val tmdb = TmdbDetailResponse(
            id = 123,
            title = "Dune",
            releaseDate = "2021-10-22",
            overview = "A mythic journey.",
            posterPath = "/abc.jpg",
            backdropPath = "/def.jpg",
            status = "Released",
            popularity = 85.5,
            voteAverage = 8.0,
            voteCount = 1000,
            imdbId = "tt1160419",
            genres = listOf(TmdbGenreDto(id = 1, name = "Sci-Fi"))
        )

        val result = tmdb.toBootstrapMediaDetail(MediaKind.MOVIE)

        assertEquals("Dune", result.title)
        assertEquals(2021, result.year)
        assertEquals("A mythic journey.", result.description)
        assertEquals(MediaKind.MOVIE, result.mediaType)
        assertEquals(123, result.tmdbId)
        assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", result.poster)
        assertEquals("https://image.tmdb.org/t/p/original/def.jpg", result.backdrop)
        assertEquals(listOf("Sci-Fi"), result.genres)
        assertEquals("Released", result.status)
        assertEquals(85.5, result.popularity)
        assertEquals(8.0, result.scoreAverage)
        assertEquals(1000, result.voteCount)
        assertEquals("tt1160419", result.imdbId)
    }

    @Test
    fun `bootstrap falls back to name for tv show`() {
        val tmdb = TmdbDetailResponse(id = 456, name = "The Bear", firstAirDate = "2022-06-23")

        val result = tmdb.toBootstrapMediaDetail(MediaKind.SHOW)

        assertEquals("The Bear", result.title)
        assertEquals(2022, result.year)
        assertEquals(MediaKind.SHOW, result.mediaType)
    }

    @Test
    fun `enrichment caps cast to fifteen`() {
        val cast = (1..20).map { CastMemberDto(id = it, name = "Actor $it") }
        val tmdb = TmdbDetailResponse(id = 1, credits = TmdbCreditsResponse(cast = cast))
        val base = MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE)

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals(15, result.cast.size)
        assertEquals("Actor 1", result.cast.first().name)
    }

    @Test
    fun `enrichment fills genres when base has none`() {
        val tmdb = TmdbDetailResponse(id = 1, genres = listOf(TmdbGenreDto(id = 1, name = "Drama")))
        val base = MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, genres = emptyList())

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals(listOf("Drama"), result.genres)
    }

    @Test
    fun `enrichment keeps base genres when present`() {
        val tmdb = TmdbDetailResponse(id = 1, genres = listOf(TmdbGenreDto(id = 1, name = "Drama")))
        val base = MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, genres = listOf("Comedy"))

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals(listOf("Comedy"), result.genres)
    }

    @Test
    fun `enrichment keeps base title when not empty`() {
        val tmdb = TmdbDetailResponse(id = 1, title = "TMDB Title")
        val base = MediaDetail(title = "MDBList Title", tmdbId = 1, mediaType = MediaKind.MOVIE)

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals("MDBList Title", result.title)
    }

    @Test
    fun `enrichment fills description when base has none`() {
        val tmdb = TmdbDetailResponse(id = 1, overview = "TMDB overview")
        val base = MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, description = null)

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals("TMDB overview", result.description)
    }

    @Test
    fun `enrichment keeps base description when present`() {
        val tmdb = TmdbDetailResponse(id = 1, overview = "TMDB overview")
        val base = MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, description = "MDBList overview")

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals("MDBList overview", result.description)
    }

    @Test
    fun `enrichment replaces popularity only when base is null or zero`() {
        val tmdb = TmdbDetailResponse(id = 1, popularity = 50.0)

        val nullPop = applyTmdbEnrichment(MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, popularity = null), tmdb)
        assertEquals(50.0, nullPop.popularity)

        val zeroPop = applyTmdbEnrichment(MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, popularity = 0.0), tmdb)
        assertEquals(50.0, zeroPop.popularity)

        val keptPop = applyTmdbEnrichment(MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE, popularity = 70.0), tmdb)
        assertEquals(70.0, keptPop.popularity)
    }

    @Test
    fun `enrichment replaces recommendations and seasons`() {
        val tmdb = TmdbDetailResponse(
            id = 1,
            recommendations = TmdbSearchResponse(
                results = listOf(TmdbSearchResultDto(id = 9, title = "Rec", mediaType = "movie", voteAverage = 7.0))
            ),
            seasons = listOf(TmdbSeasonDto(id = 1, name = "Season 1", seasonNumber = 1, episodeCount = 8))
        )
        val base = MediaDetail(title = "Base", tmdbId = 1, mediaType = MediaKind.MOVIE)

        val result = applyTmdbEnrichment(base, tmdb)

        assertEquals(1, result.recommendations.size)
        assertEquals("Rec", result.recommendations.first().title)
        assertEquals(1, result.seasons.size)
        assertEquals("Season 1", result.seasons.first().name)
    }
}
