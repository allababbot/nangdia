package com.arisman.nangdia.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class RatingTest {

    @Test
    fun `fromRaw normalizes metacritic user score on ten-point scale`() {
        val rating = Rating.fromRaw(source = "Metacritic User", value = null, score = 7.8, votes = 1200, url = null)

        assertEquals(78, rating.score)
    }

    @Test
    fun `fromRaw keeps metacritic user source label on ten-point scale`() {
        val rating = Rating.fromRaw(source = "Metacritic User", value = 7.8, score = null, votes = 1200, url = null)

        assertEquals("7.8/10", rating.label)
    }

    @Test
    fun `fromRaw keeps metacritic critic score label on hundred-point scale`() {
        val rating = Rating.fromRaw(source = "Metacritic", value = 82.0, score = null, votes = 200, url = null)

        assertEquals("82/100", rating.label)
    }

    @Test
    fun `fromRaw prefers metacritic user value when score is already normalized`() {
        val rating = Rating.fromRaw(source = "Metacritic User", value = 7.4, score = 100.0, votes = 800, url = null)

        assertEquals(74, rating.score)
        assertEquals("7.4/10", rating.label)
    }

    @Test
    fun `fromRaw shortens Roger Ebert to Ebert not Tomato`() {
        assertEquals("Ebert", Rating.fromRaw("Roger Ebert", null, null, null, null).shortName)
        assertEquals("Ebert", Rating.fromRaw("RogerEbert", null, null, null, null).shortName)
        assertEquals("Ebert", Rating.fromRaw("rogerebert", null, null, null, null).shortName)
    }

    @Test
    fun `fromRaw shortens Rotten Tomatoes to Tomato`() {
        assertEquals("Tomato", Rating.fromRaw("Rotten Tomatoes", null, null, null, null).shortName)
        assertEquals("Tomato", Rating.fromRaw("RottenTomatoes", null, null, null, null).shortName)
        assertEquals("Tomato", Rating.fromRaw("RT", null, null, null, null).shortName)
    }

    @Test
    fun `fromRaw normalizes imdb rating on ten-point scale`() {
        val rating = Rating.fromRaw(source = "IMDb", value = 7.8, score = null, votes = null, url = null)

        assertEquals(78, rating.score)
        assertEquals("7.8/10", rating.label)
        assertEquals("IMDb", rating.shortName)
        assertEquals(1, rating.order)
    }

    @Test
    fun `fromRaw normalizes trakt rating`() {
        val rating = Rating.fromRaw(source = "Trakt", value = 7.4, score = null, votes = null, url = null)

        assertEquals(74, rating.score)
        assertEquals("7.4/10", rating.label)
        assertEquals(7, rating.order)
    }

    @Test
    fun `fromRaw normalizes letterboxd rating on five-point scale`() {
        val rating = Rating.fromRaw(source = "Letterboxd", value = 3.9, score = null, votes = null, url = null)

        assertEquals(78, rating.score)
        assertEquals("3.9/5", rating.label)
        assertEquals("LBxD", rating.shortName)
        assertEquals(8, rating.order)
    }

    @Test
    fun `fromRaw assigns source sort order`() {
        assertEquals(2, Rating.fromRaw("Rotten Tomatoes", null, null, null, null).order)
        assertEquals(3, Rating.fromRaw("Popcorn", null, null, null, null).order)
        assertEquals(4, Rating.fromRaw("Metacritic User", null, null, null, null).order)
        assertEquals(5, Rating.fromRaw("Metacritic", null, null, null, null).order)
        assertEquals(6, Rating.fromRaw("TMDB", null, null, null, null).order)
        assertEquals(9, Rating.fromRaw("Roger Ebert", null, null, null, null).order)
        assertEquals(10, Rating.fromRaw("MyAnimeList", null, null, null, null).order)
        assertEquals(99, Rating.fromRaw("Unknown Source", null, null, null, null).order)
    }

    @Test
    fun `fromRaw derives tone from normalized score`() {
        assertEquals(RatingTone.HIGH, Rating.fromRaw("IMDb", 9.0, null, null, null).tone)
        assertEquals(RatingTone.MEDIUM, Rating.fromRaw("IMDb", 5.0, null, null, null).tone)
        assertEquals(RatingTone.LOW, Rating.fromRaw("IMDb", 2.0, null, null, null).tone)
        assertEquals(RatingTone.NEUTRAL, Rating.fromRaw("IMDb", null, null, null, null).tone)
    }

    @Test
    fun `scoreFromMdbList prefers explicit score then average then mdblist then rating`() {
        assertEquals(80, Rating.scoreFromMdbList(80, 90.0, null, null))
        assertEquals(90, Rating.scoreFromMdbList(null, 90.0, null, null))
        assertEquals(75, Rating.scoreFromMdbList(null, null, null, 75))
        assertEquals(60, Rating.scoreFromMdbList(null, null, 6.0, null))
        assertEquals(null, Rating.scoreFromMdbList(null, null, null, null))
    }

    @Test
    fun `scoreFromTmdb converts vote average to hundred point`() {
        assertEquals(81, Rating.scoreFromTmdb(8.1))
        assertEquals(null, Rating.scoreFromTmdb(null))
    }

    @Test
    fun `sourceUrl builds imdb url from detail`() {
        val rating = Rating.fromRaw("IMDb", 7.8, null, null, null)
        val detail = MediaDetail(title = "Dune", imdbId = "tt1160419")

        assertEquals("https://www.imdb.com/title/tt1160419/", Rating.sourceUrl(rating, detail))
    }

    @Test
    fun `sourceUrl builds rogerebert url before rotten tomatoes`() {
        val rating = Rating.fromRaw("Roger Ebert", null, 78.0, null, null)
        val detail = MediaDetail(title = "Dune")

        assertEquals("https://www.rogerebert.com/search?q=Dune", Rating.sourceUrl(rating, detail))
    }

    @Test
    fun `sourceUrl uses direct url first`() {
        val rating = Rating.fromRaw("IMDb", 7.8, null, null, "https://example.com/imdb/tt1")
        val detail = MediaDetail(title = "Dune", imdbId = "tt1160419")

        assertEquals("https://example.com/imdb/tt1", Rating.sourceUrl(rating, detail))
    }

    @Test
    fun `sourceUrl uses rt slug for rotten tomatoes`() {
        val rating = Rating.fromRaw("Rotten Tomatoes", null, 88.0, null, null)
        val detail = MediaDetail(title = "Dune", mediaType = MediaKind.MOVIE, rtSlug = "dune")

        assertEquals("https://www.rottentomatoes.com/m/dune", Rating.sourceUrl(rating, detail))
    }

    @Test
    fun `ratingTone fromScore maps thresholds`() {
        assertEquals(RatingTone.HIGH, RatingTone.fromScore(100))
        assertEquals(RatingTone.HIGH, RatingTone.fromScore(70))
        assertEquals(RatingTone.MEDIUM, RatingTone.fromScore(69))
        assertEquals(RatingTone.MEDIUM, RatingTone.fromScore(40))
        assertEquals(RatingTone.LOW, RatingTone.fromScore(39))
        assertEquals(RatingTone.NEUTRAL, RatingTone.fromScore(null))
    }
}
